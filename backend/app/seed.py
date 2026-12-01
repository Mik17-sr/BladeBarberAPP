"""Idempotently create sample catalog data and explicitly configured role accounts."""

from collections import Counter
from collections.abc import Callable, Mapping
from datetime import date, datetime, time, timedelta
from decimal import Decimal

from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict
from sqlalchemy import func, select
from sqlalchemy.orm import Session

from app.core.config import BACKEND_DIR
from app.core.security import hash_password
from app.infrastructure.database import SessionLocal
from app.infrastructure.models import (
    Administrator,
    Appointment,
    AvailabilityNotice,
    Barber,
    Commission,
    CommissionConfiguration,
    BarbershopSettings,
    Client,
    Expense,
    GameReward,
    InventoryItem,
    InventoryMovement,
    LunchBreak,
    LoyaltyConfiguration,
    LoyaltyCard,
    Notification,
    Payment,
    Post,
    Promotion,
    QueueConfiguration,
    Review,
    Schedule,
    Service,
    User,
    Wall,
    WaitlistEntry,
    appointment_services,
    barber_services,
    waitlist_entry_services,
)
from app.infrastructure.database import utc_now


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


def _sample_user(db: Session, username: str, role: str) -> User:
    user = db.scalar(select(User).where(User.username == username))
    if user is None or user.role != role:
        raise ValueError(f"Expected sample account '{username}' with role '{role}'.")
    return user


def _ensure_demo_service(
    db: Session, name: str, description: str, price: str, duration: int
) -> Service:
    service = db.scalar(select(Service).where(Service.name == name))
    if service is None:
        service = Service(
            name=name,
            description=description,
            price=Decimal(price),
            duration_minutes=duration,
        )
        db.add(service)
        db.flush()
    return service


def _link_barber_service(db: Session, barber_id: int, service_id: int) -> None:
    found = db.execute(
        select(barber_services.c.barber_id).where(
            barber_services.c.barber_id == barber_id,
            barber_services.c.service_id == service_id,
        )
    ).first()
    if found is None:
        db.execute(
            barber_services.insert().values(
                barber_id=barber_id,
                service_id=service_id,
            )
        )


def _ensure_demo_appointment(
    db: Session,
    client_id: int,
    barber_id: int,
    appointment_date: date,
    appointment_time: time,
    status: str,
    service_ids: list[int],
) -> tuple[Appointment, bool]:
    appointment = db.scalar(
        select(Appointment).where(
            Appointment.client_id == client_id,
            Appointment.barber_id == barber_id,
            Appointment.appointment_date == appointment_date,
            Appointment.appointment_time == appointment_time,
        )
    )
    created = appointment is None
    if appointment is None:
        appointment = Appointment(
            client_id=client_id,
            barber_id=barber_id,
            appointment_date=appointment_date,
            appointment_time=appointment_time,
            status=status,
        )
        db.add(appointment)
        db.flush()
    for service_id in service_ids:
        exists = db.execute(
            select(appointment_services.c.appointment_id).where(
                appointment_services.c.appointment_id == appointment.appointment_id,
                appointment_services.c.service_id == service_id,
            )
        ).first()
        if exists is None:
            db.execute(
                appointment_services.insert().values(
                    appointment_id=appointment.appointment_id,
                    service_id=service_id,
                )
            )
    return appointment, created


def _demo_future_date(start: date, offset: int) -> date:
    candidate = start + timedelta(days=offset)
    while candidate.weekday() == 6:
        candidate += timedelta(days=1)
    return candidate


def _ensure_demo_wall_post(db: Session, user_id: int, content: str) -> bool:
    wall = db.scalar(select(Wall).where(Wall.user_id == user_id))
    if wall is None:
        wall = Wall(user_id=user_id)
        db.add(wall)
        db.flush()
    post = db.scalar(
        select(Post).where(
            Post.wall_id == wall.wall_id,
            Post.content == content,
        )
    )
    if post is not None:
        return False
    db.add(Post(wall_id=wall.wall_id, content=content, date=date.today()))
    return True


def seed_demo_data(
    passwords: Mapping[str, str | None] | None = None,
    session_factory: Callable[[], Session] = SessionLocal,
) -> dict[str, int]:
    """Create reusable, non-destructive records for exercising the app's workflows."""
    seed(passwords=passwords, session_factory=session_factory)
    inserted: Counter[str] = Counter()
    today = date.today()
    now = utc_now()

    with session_factory() as db:
        with db.begin():
            admin = _sample_user(db, "admin", "admin")
            barber_user = _sample_user(db, "barber", "barber")
            client_user = _sample_user(db, "client", "client")
            barber_id = barber_user.user_id
            client_id = client_user.user_id

            barber_user.specialty = barber_user.specialty or "Cortes clásicos y barba"
            barber_user.bio = barber_user.bio or "Barbero de ejemplo para probar el equipo."

            services = [
                _ensure_demo_service(
                    db, "Afeitado clásico", "Afeitado tradicional con toalla caliente.",
                    "14000", 30,
                ),
                _ensure_demo_service(
                    db, "Tratamiento capilar", "Lavado y tratamiento hidratante.",
                    "22000", 40,
                ),
            ]
            for service in db.scalars(select(Service)).all():
                _link_barber_service(db, barber_id, service.service_id)

            existing_schedule_days = set(
                db.scalars(
                    select(Schedule.weekday).where(Schedule.barber_id == barber_id)
                ).all()
            )
            for weekday in range(1, 7):
                if weekday not in existing_schedule_days:
                    db.add(
                        Schedule(
                            barber_id=barber_id,
                            weekday=weekday,
                            start_time=time(8),
                            end_time=time(18),
                        )
                    )
                    inserted["schedules"] += 1

            service_rows = db.scalars(select(Service).order_by(Service.service_id)).all()
            appointment_service_ids = [row.service_id for row in service_rows[:2]]

            completed_unreviewed, created = _ensure_demo_appointment(
                db, client_id, barber_id, today, time(8), "completed",
                appointment_service_ids[:1],
            )
            inserted["appointments"] += int(created)
            completed_reviewed, created = _ensure_demo_appointment(
                db, client_id, barber_id, today, time(9), "completed",
                appointment_service_ids[:1],
            )
            inserted["appointments"] += int(created)
            _, created = _ensure_demo_appointment(
                db, client_id, barber_id, _demo_future_date(today, 2), time(10),
                "pending", appointment_service_ids[:1],
            )
            inserted["appointments"] += int(created)
            _, created = _ensure_demo_appointment(
                db, client_id, barber_id, _demo_future_date(today, 3), time(14),
                "confirmed", appointment_service_ids[:1],
            )
            inserted["appointments"] += int(created)

            for appointment in (completed_unreviewed, completed_reviewed):
                if db.scalar(
                    select(Payment.payment_id).where(
                        Payment.appointment_id == appointment.appointment_id
                    )
                ) is None:
                    amount = sum(
                        (
                            service.price
                            for service in db.scalars(
                                select(Service)
                                .join(
                                    appointment_services,
                                    appointment_services.c.service_id == Service.service_id,
                                )
                                .where(
                                    appointment_services.c.appointment_id
                                    == appointment.appointment_id
                                )
                            ).all()
                        ),
                        Decimal("0"),
                    )
                    db.add(
                        Payment(
                            appointment_id=appointment.appointment_id,
                            amount=amount,
                            payment_method="cash",
                            payment_date=datetime.combine(
                                appointment.appointment_date,
                                appointment.appointment_time,
                            ),
                        )
                    )
                    inserted["payments"] += 1

            existing_review = db.scalar(
                select(Review).where(
                    Review.appointment_id == completed_reviewed.appointment_id
                )
            )
            if existing_review is None:
                db.add(
                    Review(
                        appointment_id=completed_reviewed.appointment_id,
                        client_id=client_id,
                        barber_id=barber_id,
                        appointment_rating=5,
                        service_rating=5,
                        result_rating=4,
                        notes="Corte de ejemplo para revisar las valoraciones.",
                    )
                )
                inserted["reviews"] += 1

            if db.scalar(
                select(QueueConfiguration.configuration_id).where(
                    QueueConfiguration.active.is_(True),
                    QueueConfiguration.end_date >= now,
                )
            ) is None:
                db.query(QueueConfiguration).filter(
                    QueueConfiguration.active.is_(True)
                ).update({"active": False})
                db.add(
                    QueueConfiguration(
                        start_date=now - timedelta(minutes=1),
                        end_date=now + timedelta(days=7),
                        active=True,
                        service_interval_minutes=30,
                    )
                )
                inserted["queue_configurations"] += 1

            active_queue = db.scalar(
                select(WaitlistEntry).where(
                    WaitlistEntry.client_id == client_id,
                    WaitlistEntry.status.in_(["waiting", "assigned", "in_service"]),
                )
            )
            if active_queue is None:
                last_position = db.scalar(
                    select(func.max(WaitlistEntry.position)).where(
                        WaitlistEntry.status.in_(["waiting", "assigned", "in_service"])
                    )
                ) or 0
                entry = WaitlistEntry(
                    client_id=client_id,
                    barber_id=None,
                    position=last_position + 1,
                    status="waiting",
                )
                db.add(entry)
                db.flush()
                for service_id in appointment_service_ids[:1]:
                    db.execute(
                        waitlist_entry_services.insert().values(
                            queue_entry_id=entry.queue_entry_id,
                            service_id=service_id,
                        )
                    )
                inserted["queue_entries"] += 1

            if not db.scalar(
                select(Promotion.promotion_id).where(
                    Promotion.name == "Semana BladeBarber de prueba"
                )
            ):
                db.add(
                    Promotion(
                        name="Semana BladeBarber de prueba",
                        description="Promoción de ejemplo para validar el apartado de ofertas.",
                        terms="Solo para pruebas; no representa una oferta real.",
                        start_date=today - timedelta(days=1),
                        expiration_date=today + timedelta(days=30),
                        active=True,
                        created_by=admin.user_id,
                    )
                )
                inserted["promotions"] += 1

            card = db.scalar(
                select(LoyaltyCard).where(LoyaltyCard.client_id == client_id)
            )
            if card is None:
                db.add(
                    LoyaltyCard(
                        client_id=client_id,
                        accumulated_visits=10,
                        benefit_active=True,
                        benefit_date=today,
                    )
                )
                inserted["loyalty_cards"] += 1

            available_reward = db.scalar(
                select(GameReward.id).where(
                    GameReward.client_id == client_id,
                    GameReward.appointment_id.is_(None),
                    GameReward.redeemed_at.is_(None),
                    GameReward.expires_at > now,
                )
            )
            if available_reward is None:
                db.add(
                    GameReward(
                        client_id=client_id,
                        amount=Decimal("2000"),
                        expires_at=now + timedelta(days=7),
                    )
                )
                inserted["game_rewards"] += 1

            for user in (admin, barber_user, client_user):
                message = "Notificación de ejemplo para probar lectura y avisos."
                if db.scalar(
                    select(Notification.id).where(
                        Notification.user_id == user.user_id,
                        Notification.message == message,
                        Notification.read.is_(False),
                    )
                ) is None:
                    db.add(
                        Notification(
                            user_id=user.user_id,
                            type="demo",
                            message=message,
                            read=False,
                        )
                    )
                    inserted["notifications"] += 1

            for user_id, content in (
                (
                    client_id,
                    "Publicación de ejemplo: comparte tu nuevo estilo con la comunidad.",
                ),
                (
                    barber_id,
                    "Publicación de ejemplo del barbero: agenda abierta esta semana.",
                ),
                (
                    admin.user_id,
                    "Aviso de ejemplo de BladeBarber para probar el muro.",
                ),
            ):
                inserted["posts"] += int(
                    _ensure_demo_wall_post(db, user_id, content)
                )

            if db.scalar(
                select(AvailabilityNotice.id).where(
                    AvailabilityNotice.barber_id == barber_id,
                    AvailabilityNotice.reason == "Aviso de disponibilidad de ejemplo.",
                    AvailabilityNotice.status == "pending",
                )
            ) is None:
                db.add(
                    AvailabilityNotice(
                        barber_id=barber_id,
                        date=_demo_future_date(today, 10),
                        type="advance_cancellation",
                        reason="Aviso de disponibilidad de ejemplo.",
                        affected_time=time(17),
                        status="pending",
                    )
                )
                inserted["availability_notices"] += 1

            lunch_date = _demo_future_date(today, 5)
            if db.scalar(
                select(LunchBreak.id).where(
                    LunchBreak.barber_id == barber_id,
                    LunchBreak.date == lunch_date,
                )
            ) is None:
                db.add(
                    LunchBreak(
                        barber_id=barber_id,
                        date=lunch_date,
                        start_time=time(13),
                        end_time=time(14),
                        automatic=False,
                    )
                )
                inserted["lunch_breaks"] += 1

            if db.scalar(
                select(CommissionConfiguration.id).where(
                    CommissionConfiguration.service_id == appointment_service_ids[0],
                    CommissionConfiguration.effective_from == today - timedelta(days=30),
                )
            ) is None:
                db.add(
                    CommissionConfiguration(
                        service_id=appointment_service_ids[0],
                        percentage=Decimal("15"),
                        effective_from=today - timedelta(days=30),
                    )
                )
                inserted["commission_configurations"] += 1
            db.flush()

            for appointment in (completed_unreviewed, completed_reviewed):
                if db.scalar(
                    select(Commission.id).where(
                        Commission.appointment_id == appointment.appointment_id
                    )
                ) is None:
                    appointment_services_rows = db.scalars(
                        select(Service)
                        .join(
                            appointment_services,
                            appointment_services.c.service_id == Service.service_id,
                        )
                        .where(
                            appointment_services.c.appointment_id
                            == appointment.appointment_id
                        )
                    ).all()
                    base_amount = sum(
                        (service.price for service in appointment_services_rows),
                        Decimal("0"),
                    )
                    configuration = db.scalar(
                        select(CommissionConfiguration)
                        .where(
                            CommissionConfiguration.service_id
                            == appointment_services_rows[0].service_id,
                            CommissionConfiguration.effective_from
                            <= appointment.appointment_date,
                        )
                        .order_by(CommissionConfiguration.effective_from.desc())
                        .limit(1)
                    )
                    percentage = configuration.percentage if configuration else Decimal("10")
                    db.add(
                        Commission(
                            barber_id=barber_id,
                            appointment_id=appointment.appointment_id,
                            commission_configuration_id=configuration.id if configuration else None,
                            base_amount=base_amount,
                            percentage=percentage,
                            commission_amount=base_amount * percentage / 100,
                            date=appointment.appointment_date,
                        )
                    )
                    inserted["commissions"] += 1

            inventory_specs = (
                ("Pomada de prueba BladeBarber", "unidad", Decimal("12"), Decimal("3")),
                ("Aceite para barba de prueba", "frasco", Decimal("8"), Decimal("2")),
            )
            for name, unit, quantity, minimum in inventory_specs:
                item = db.scalar(
                    select(InventoryItem).where(InventoryItem.name == name)
                )
                if item is None:
                    item = InventoryItem(
                        name=name,
                        unit=unit,
                        current_quantity=quantity,
                        minimum_quantity=minimum,
                        description="Artículo de ejemplo para probar inventario.",
                        low_stock_alert=False,
                    )
                    db.add(item)
                    db.flush()
                    db.add(
                        InventoryMovement(
                            inventory_item_id=item.id,
                            type="stock_in",
                            quantity=quantity,
                            reason="Existencia inicial de ejemplo.",
                            recorded_by=admin.user_id,
                        )
                    )
                    inserted["inventory_items"] += 1
                    inserted["inventory_movements"] += 1

            expense_description = "Gasto de ejemplo para pruebas del panel."
            if db.scalar(
                select(Expense.id).where(
                    Expense.description == expense_description
                )
            ) is None:
                db.add(
                    Expense(
                        category="Insumos",
                        description=expense_description,
                        amount=Decimal("12500"),
                        date=today,
                        supplier="Proveedor de prueba",
                        recorded_by=admin.user_id,
                    )
                )
                inserted["expenses"] += 1

    summary = dict(inserted)
    print("Functional demo data is ready; existing records and passwords were preserved.")
    print(", ".join(f"{key}={value}" for key, value in sorted(summary.items())))
    return summary


if __name__ == "__main__":
    seed_demo_data()
