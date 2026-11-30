"""Create local development accounts and sample services (safe to run repeatedly)."""

import os
from datetime import datetime, timedelta
from decimal import Decimal

from sqlalchemy import select

from app.core.security import hash_password
from app.infrastructure.database import Base, SessionLocal, engine
from app.infrastructure.models import Administrator, Barber, Client, QueueConfiguration, Service, User, barber_services


def seed() -> None:
    Base.metadata.create_all(bind=engine)
    accounts = (
        ("Blade Barber Admin", "admin", "admin@bladebarber.local", "admin", Administrator),
        ("Santiago Barber", "barber", "barber@bladebarber.local", "barber", Barber),
        ("Cliente Demo", "client", "client@bladebarber.local", "client", Client),
    )
    password = os.environ.get("BLADEBARBER_DEV_PASSWORD", "BladeDemo2026!")
    with SessionLocal() as db:
        for name, username, email, role, model in accounts:
            user = db.scalar(select(User).where(User.username == username))
            if user is None:
                user = User(name=name, username=username, email=email, role=role,
                            phone="3001234567", password_hash=hash_password(password))
                db.add(user)
                db.flush()
            if db.get(model, user.user_id) is None:
                db.add(model(**{model.__table__.primary_key.columns.keys()[0]: user.user_id}))
        if db.scalar(select(Service.service_id).limit(1)) is None:
            db.add_all([
                Service(name="Corte clásico", description="Corte tradicional", price=Decimal("18000"), duration_minutes=30),
                Service(name="Corte y barba", description="Corte más arreglo de barba", price=Decimal("28000"), duration_minutes=50),
            ])
        db.commit()
        barber = db.scalar(select(User).where(User.username == "barber"))
        services = db.scalars(select(Service)).all()
        if barber and services:
            db.execute(barber_services.insert().prefix_with("OR IGNORE"), [
                {"barber_id": barber.user_id, "service_id": service.service_id} for service in services
            ])
        if db.scalar(select(QueueConfiguration.configuration_id).limit(1)) is None:
            db.add(QueueConfiguration(
                start_date=datetime.now() - timedelta(hours=1),
                end_date=datetime.now() + timedelta(hours=12),
                active=True, service_interval_minutes=30,
            ))
        db.commit()
    print("Development accounts ready: admin, barber, client")
    print("Password: set BLADEBARBER_DEV_PASSWORD to override the local default")


if __name__ == "__main__":
    seed()
