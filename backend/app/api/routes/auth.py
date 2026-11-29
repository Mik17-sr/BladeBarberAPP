import smtplib
import uuid
from datetime import datetime, timedelta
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
    message["Subject"] = "BladeBarber password reset"
    message["From"] = settings.smtp_from
    message["To"] = email
    message.set_content(
        "You requested a password reset.\n"
        f"One-time token (valid for 30 minutes): {raw_token}\n"
        "Submit it to POST /auth/password/reset along with your email and new password."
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
    return {"message": "Submit the token to POST /auth/password/reset to complete the reset."}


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

