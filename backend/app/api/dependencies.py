from collections.abc import Callable

from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from sqlalchemy.orm import Session

from app.core.security import decode_access_token
from app.infrastructure.database import get_db
from app.infrastructure.models import ApiToken, User

bearer_scheme = HTTPBearer(auto_error=False)


def get_current_user(
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer_scheme),
    db: Session = Depends(get_db),
) -> User:
    if credentials is None or credentials.scheme.lower() != "bearer":
        raise HTTPException(status.HTTP_401_UNAUTHORIZED, 'A bearer token is required.')
    claims = decode_access_token(credentials.credentials)
    if claims is None:
        raise HTTPException(status.HTTP_401_UNAUTHORIZED, 'The token is invalid or has expired.')
    token = db.query(ApiToken).filter_by(token_id=claims["jti"], revoked=False).first()
    user = db.get(User, int(claims["sub"]))
    if token is None or user is None or not user.is_active or token.user_id != user.user_id:
        raise HTTPException(status.HTTP_401_UNAUTHORIZED, 'This session is no longer active.')
    return user


def require_roles(*roles: str) -> Callable:
    def role_dependency(user: User = Depends(get_current_user)) -> User:
        if user.role not in roles:
            raise HTTPException(status.HTTP_403_FORBIDDEN, 'You are not authorized to perform this operation.')
        return user

    return role_dependency
