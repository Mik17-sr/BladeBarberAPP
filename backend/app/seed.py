"""Idempotently create sample catalog data and explicitly configured role accounts."""

from collections.abc import Callable, Mapping
from datetime import time
from decimal import Decimal

from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.core.config import BACKEND_DIR
from app.core.security import hash_password
from app.infrastructure.database import SessionLocal
from app.infrastructure.models import (
    Administrator,
    Barber,
    BarbershopSettings,
    Client,
    LoyaltyConfiguration,
    Service,
    User,
    barber_services,
)


class SeedPasswords(BaseSettings):
    admin: str | None = Field(default=None, validation_alias="BLADEBARBER_INITIAL_ADMIN_PASSWORD")
    barber: str | None = Field(default=None, validation_alias="BLADEBARBER_INITIAL_BARBER_PASSWORD")
    client: str | None = Field(default=None, validation_alias="BLADEBARBER_INITIAL_CLIENT_PASSWORD")

    model_config = SettingsConfigDict(
        env_file=BACKEND_DIR / ".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )


def _validated_passwords(passwords: Mapping[str, str | None]) -> dict[str, str]:
    environment_names = {
        "admin": "BLADEBARBER_INITIAL_ADMIN_PASSWORD",
        "barber": "BLADEBARBER_INITIAL_BARBER_PASSWORD",
        "client": "BLADEBARBER_INITIAL_CLIENT_PASSWORD",
    }
    values: dict[str, str] = {}
    missing: list[str] = []
    for role, name in environment_names.items():
        value = passwords.get(role)
        if not value:
            missing.append(name)
        else:
            values[role] = value
    if missing:
        raise ValueError(f"Configure these local password variables before seeding: {', '.join(missing)}")

    if any(len(value) < 12 for value in values.values()):
        raise ValueError("Each initial account password must contain at least 12 characters.")
    if len(set(values.values())) != len(values):
        raise ValueError("Use a different password for each initial account.")
    return values


def ensure_catalog_and_configuration(db: Session) -> list[Service]:
    sample_services = (
        ("Corte clásico", "Corte tradicional", Decimal("18000"), 30),
        ("Corte y barba", "Corte más arreglo de barba", Decimal("28000"), 50),
    )
    services: list[Service] = []
    for name, description, price, duration in sample_services:
        service = db.scalar(select(Service).where(Service.name == name))
        if service is None:
            service = Service(
                name=name,
                description=description,
                price=price,
                duration_minutes=duration,
            )
            db.add(service)
            db.flush()
        services.append(service)

    settings = db.scalar(select(BarbershopSettings).limit(1))
    if settings is None:
        db.add(BarbershopSettings(
            business_name="BladeBarber",
            opening_time=time(8),
            closing_time=time(20),
            is_open=True,
        ))

    loyalty_settings = {
        row.key: row for row in db.scalars(select(LoyaltyConfiguration)).all()
    }
    for key, value in (
        ("visit_threshold", "10"),
        ("benefit_description", "Corte gratis"),
    ):
        if key not in loyalty_settings:
            db.add(LoyaltyConfiguration(key=key, value=value))

    return services


def _ensure_accounts(db: Session, passwords: Mapping[str, str]) -> Barber:
    accounts = (
        ("Administrador BladeBarber", "admin", "admin@example.com", "admin", Administrator, "administrator_id"),
        ("Barbero de ejemplo", "barber", "barber@example.com", "barber", Barber, "barber_id"),
        ("Cliente de ejemplo", "client", "client@example.com", "client", Client, "client_id"),
    )
    barber_record: Barber | None = None
    for name, username, email, role, profile_model, profile_id in accounts:
        user = db.scalar(select(User).where(User.username == username))
        email_owner = db.scalar(select(User).where(User.email == email))
        if user is not None and (user.email != email or user.role != role):
            raise ValueError(f"Existing account '{username}' does not match the sample account; no records were changed.")
        if user is None and email_owner is not None:
            raise ValueError(f"Sample email '{email}' is already assigned to another account; no records were changed.")
        if user is None:
            user = User(
                name=name,
                username=username,
                email=email,
                role=role,
                password_hash=hash_password(passwords[role]),
            )
            db.add(user)
            db.flush()

        if db.get(profile_model, user.user_id) is None:
            db.add(profile_model(**{profile_id: user.user_id}))
            db.flush()
        if role == "barber":
            barber_record = db.get(Barber, user.user_id)

    if barber_record is None:
        raise RuntimeError("The sample barber profile could not be created.")
    return barber_record


def seed(
    passwords: Mapping[str, str | None] | None = None,
    session_factory: Callable[[], Session] = SessionLocal,
) -> None:
    if passwords is None:
        configured = SeedPasswords()
        passwords = {
            "admin": configured.admin,
            "barber": configured.barber,
            "client": configured.client,
        }
    validated_passwords = _validated_passwords(passwords)

    with session_factory() as db:
        with db.begin():
            barber = _ensure_accounts(db, validated_passwords)
            services = ensure_catalog_and_configuration(db)
            for service in services:
                association = db.execute(
                    select(barber_services.c.barber_id).where(
                        barber_services.c.barber_id == barber.barber_id,
                        barber_services.c.service_id == service.service_id,
                    )
                ).first()
                if association is None:
                    db.execute(barber_services.insert().values(
                        barber_id=barber.barber_id,
                        service_id=service.service_id,
                    ))

    print("Sample accounts, services, barbershop settings, and loyalty settings are ready.")
    print("Existing account passwords are never changed; password values are not printed.")


if __name__ == "__main__":
    seed()
