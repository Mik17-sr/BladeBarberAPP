import smtplib
import uuid
from datetime import datetime, timedelta
from html import escape
from email.message import EmailMessage

from fastapi import APIRouter, Depends, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.api.dependencies import bearer_scheme, get_current_user, require_roles
from app.api.schemas import LoginInput, PasswordResetInput, RegisterInput
from app.application.common import public_user
from app.core.config import settings
from app.core.security import (
    create_access_token,
    hash_password,
    hash_token,
    make_reset_token,
    verify_password,
)
from app.infrastructure.database import get_db, utc_now
from app.infrastructure.models import (
    Administrator,
    ApiToken,
    Barber,
    Client,
    PasswordReset,
    User,
)

router = APIRouter(tags=["Authentication"])


@router.get("/auth/login")
def login_info():
    return {"message": "Use POST /auth/login to get a bearer token."}


@router.post("/auth/login")
def login(payload: LoginInput, db: Session = Depends(get_db)):
    user = db.scalar(
        select(User).where(User.username == payload.username, User.is_active.is_(True))
    )
    if user is None or not verify_password(payload.password, user.password_hash):
        raise HTTPException(status.HTTP_401_UNAUTHORIZED, 'Invalid username or password.')

    token_id = uuid.uuid4().hex
    access_token, expires_at = create_access_token(user.user_id, user.role, token_id)
    db.add(ApiToken(token_id=token_id, user_id=user.user_id, expires_at=expires_at))
    db.commit()
    return {
        "access_token": access_token,
        "token_type": "bearer",
        "expires_at": expires_at.isoformat(),
        "user": public_user(user),
    }


@router.post("/auth/register", status_code=status.HTTP_201_CREATED)
def register(payload: RegisterInput, db: Session = Depends(get_db)):
    existing = db.scalar(
        select(User).where(
            (User.username == payload.username) | (User.email == str(payload.email))
        )
    )
    if existing:
        raise HTTPException(status.HTTP_409_CONFLICT, 'The username or email is already registered.')
    user = User(
        name=payload.name.strip(),
        username=payload.username.strip(),
        email=str(payload.email),
        phone=payload.phone.strip(),
        password_hash=hash_password(payload.password),
        role='client',
        is_active=True,
    )
    db.add(user)
    db.flush()
    db.add(Client(client_id=user.user_id))
    db.commit()
    db.refresh(user)
    return {"message": 'Account created successfully.', "user": public_user(user)}


@router.post("/auth/password/forgot")
def request_password_reset(body: dict, db: Session = Depends(get_db)):
    email = str(body.get("email", "")).strip().lower()
    if "@" not in email:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Enter a valid email address.')
    if not all((settings.smtp_host, settings.smtp_from)):
        raise HTTPException(
            status.HTTP_503_SERVICE_UNAVAILABLE,
            'Password recovery is unavailable; configure SMTP_HOST and SMTP_FROM.',
        )
    user = db.scalar(select(User).where(User.email == email, User.is_active.is_(True)))
    if user is None:
        return {"message": 'If the email exists, reset instructions will be sent shortly.'}
    raw_token = make_reset_token()
    reset_token_hash = hash_token(raw_token)
    reset = db.get(PasswordReset, email)
    if reset is None:
        reset = PasswordReset(email=email, token_hash=reset_token_hash,
                              expires_at=utc_now() + timedelta(minutes=30))
        db.add(reset)
    else:
        reset.token_hash = reset_token_hash
        reset.expires_at = utc_now() + timedelta(minutes=30)
    db.commit()
    message = EmailMessage()
    message["Subject"] = "Restablece tu contraseña | BladeBarber"
    message["From"] = settings.smtp_from
    message["To"] = email
    message.set_content(
        "Hola,\n\n"
        "Recibimos una solicitud para cambiar la contraseña de tu cuenta de BladeBarber.\n\n"
        f"Código de seguridad: {raw_token}\n\n"
        "Ingresa este código en la pantalla de recuperación de la app. "
        "Por seguridad, vence en 30 minutos y solo se puede usar una vez.\n\n"
        "Si no solicitaste este cambio, puedes ignorar este correo; tu contraseña seguirá igual.\n\n"
        "El equipo de BladeBarber"
    )
    safe_token = escape(raw_token)
    message.add_alternative(
        f"""\
<!doctype html>
<html lang="es">
  <head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light">
    <title>Restablece tu contraseña | BladeBarber</title>
  </head>
  <body style="margin:0;padding:0;background-color:#f2f0eb;font-family:Arial,Helvetica,sans-serif;color:#242321;">
    <div style="display:none;max-height:0;overflow:hidden;opacity:0;">
      Tu código de seguridad de BladeBarber vence en 30 minutos.
    </div>
    <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color:#f2f0eb;">
      <tr>
        <td align="center" style="padding:36px 16px;">
          <table role="presentation" width="600" cellpadding="0" cellspacing="0" style="width:100%;max-width:600px;background-color:#ffffff;border-radius:16px;overflow:hidden;">
            <tr>
              <td style="padding:28px 36px;background-color:#171715;border-bottom:4px solid #c9a84c;">
                <p style="margin:0;color:#e3c56f;font-size:13px;font-weight:bold;letter-spacing:3px;">BLADEBARBER</p>
                <p style="margin:8px 0 0;color:#c5c2bb;font-size:13px;">Estilo, cuidado y confianza.</p>
              </td>
            </tr>
            <tr>
              <td style="padding:38px 36px 32px;">
                <p style="margin:0 0 10px;color:#a27f28;font-size:12px;font-weight:bold;letter-spacing:1.5px;text-transform:uppercase;">Seguridad de tu cuenta</p>
                <h1 style="margin:0 0 16px;color:#20201e;font-size:28px;line-height:1.25;">Restablece tu contraseña</h1>
                <p style="margin:0 0 14px;color:#55534e;font-size:16px;line-height:1.6;">Hola,</p>
                <p style="margin:0 0 24px;color:#55534e;font-size:16px;line-height:1.6;">Recibimos una solicitud para cambiar la contraseña de tu cuenta. Ingresa este código en la pantalla de recuperación de la app:</p>
                <table role="presentation" width="100%" cellpadding="0" cellspacing="0">
                  <tr>
                    <td align="center" style="padding:20px 12px;background-color:#f8f6f0;border:1px solid #e8dfc7;border-radius:10px;">
                      <span style="color:#29271f;font-family:Consolas,'Courier New',monospace;font-size:24px;font-weight:bold;letter-spacing:3px;word-break:break-all;">{safe_token}</span>
                    </td>
                  </tr>
                </table>
                <p style="margin:20px 0 0;color:#6b675e;font-size:14px;line-height:1.6;"><strong>Este código vence en 30 minutos</strong> y solo se puede usar una vez.</p>
                <p style="margin:14px 0 0;color:#6b675e;font-size:14px;line-height:1.6;">Si no solicitaste este cambio, ignora este correo. Tu contraseña seguirá igual.</p>
              </td>
            </tr>
            <tr>
              <td style="padding:20px 36px;background-color:#f8f7f4;border-top:1px solid #ece9e2;">
                <p style="margin:0;color:#77736a;font-size:12px;line-height:1.6;">Este mensaje fue enviado automáticamente para proteger tu cuenta. No respondas a este correo.</p>
                <p style="margin:10px 0 0;color:#a27f28;font-size:12px;font-weight:bold;letter-spacing:1px;">EL EQUIPO DE BLADEBARBER</p>
              </td>
            </tr>
          </table>
        </td>
      </tr>
    </table>
  </body>
</html>
""",
        subtype="html",
    )
    try:
        with smtplib.SMTP(settings.smtp_host, settings.smtp_port, timeout=10) as smtp:
            smtp.starttls()
            if settings.smtp_username and settings.smtp_password:
                smtp.login(settings.smtp_username, settings.smtp_password)
            smtp.send_message(message)
    except (OSError, smtplib.SMTPException) as exc:
        db.rollback()
        db.query(PasswordReset).filter_by(
            email=email,
            token_hash=reset_token_hash,
        ).delete(synchronize_session=False)
        db.commit()
        raise HTTPException(status.HTTP_502_BAD_GATEWAY, 'The email could not be sent.') from exc
    return {"message": 'If the email exists, reset instructions will be sent shortly.'}


@router.get("/auth/password/reset/{token}")
def reset_password_info(token: str):
    return {"message": "Use the password recovery form in the app to choose a new password."}


@router.post("/auth/password/reset")
def reset_password(payload: PasswordResetInput, db: Session = Depends(get_db)):
    reset = db.get(PasswordReset, str(payload.email))
    if (
        reset is None
        or reset.expires_at < utc_now()
        or reset.token_hash != hash_token(payload.token)
    ):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'The token is invalid or has expired.')
    user = db.scalar(select(User).where(User.email == str(payload.email)))
    if user is None:
        raise HTTPException(status.HTTP_404_NOT_FOUND, 'User not found.')
    user.password_hash = hash_password(payload.password)
    db.delete(reset)
    db.query(ApiToken).filter_by(user_id=user.user_id).update({"revoked": True})
    db.commit()
    return {"message": 'Password reset successfully.'}


@router.post("/auth/logout")
def logout(
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer_scheme),
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    from app.core.security import decode_access_token

    claims = decode_access_token(credentials.credentials) if credentials else None
    if claims:
        token = db.scalar(select(ApiToken).where(ApiToken.token_id == claims["jti"]))
        if token and token.user_id == user.user_id:
            token.revoked = True
            db.commit()
    return {"message": 'Signed out successfully.'}

