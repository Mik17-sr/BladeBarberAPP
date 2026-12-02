from collections.abc import Generator
from datetime import datetime, timezone

from sqlalchemy import create_engine
from sqlalchemy.engine import make_url
from sqlalchemy.orm import DeclarativeBase, Session, sessionmaker

from app.core.config import settings


class Base(DeclarativeBase):
    pass


def normalize_database_url(url: str) -> str:
    if url.startswith("postgres://"):
        url = "postgresql://" + url.removeprefix("postgres://")
    if url.startswith(("postgresql://", "postgresql+psycopg://")):
        parsed_url = make_url(url)
        query = dict(parsed_url.query)
        query.pop("pgbouncer", None)
        query.setdefault("sslmode", "require")
        return parsed_url.set(
            drivername="postgresql+psycopg",
            query=query,
        ).render_as_string(hide_password=False)
    return url


database_url = normalize_database_url(settings.database_url)
if database_url.startswith("sqlite"):
    connect_args = {"check_same_thread": False}
elif database_url.startswith("postgresql+psycopg://"):
    connect_args = {"prepare_threshold": None}
else:
    connect_args = {}
engine = create_engine(database_url, pool_pre_ping=True, connect_args=connect_args)
SessionLocal = sessionmaker(bind=engine, autoflush=False, expire_on_commit=False)


def utc_now() -> datetime:
    return datetime.now(timezone.utc).replace(tzinfo=None)


def get_db() -> Generator[Session, None, None]:
    db = SessionLocal()
    try:
        yield db
    except Exception:
        raise
    else:
        pending = db.info.pop("pending_push_notifications", [])
        if pending:
            from app.infrastructure.push_notifications import dispatch_pending_notifications

            dispatch_pending_notifications(db, pending)
    finally:
        db.close()
