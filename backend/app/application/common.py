from datetime import date, time
from decimal import Decimal

from fastapi import HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.infrastructure.models import (
    Appointment,
    GameReward,
    Service,
    User,
    WaitlistEntry,
    appointment_services,
)
from app.infrastructure.media_storage import public_media_url


def public_user(user: User) -> dict:
    return {
        'user_id': user.user_id,
        'name': user.name,
        'username': user.username,
        "email": user.email,
        'phone': user.phone,
        'role': user.role,
        'photo': public_media_url(user.photo),
    }


def service_payload(service: Service) -> dict:
    return {
        'service_id': service.service_id,
        'name': service.name,
        'description': service.description,
        'price': float(service.price),
        'duration_minutes': service.duration_minutes,
    }


def services_for_appointment(db: Session, appointment_id: int) -> list[Service]:
    return list(
        db.scalars(
            select(Service)
            .join(appointment_services, Service.service_id == appointment_services.c.service_id)
            .where(appointment_services.c.appointment_id == appointment_id)
        )
    )


def appointment_payload(db: Session, appointment: Appointment) -> dict:
    services = services_for_appointment(db, appointment.appointment_id)
    client = db.get(User, appointment.client_id)
    barber = db.get(User, appointment.barber_id)
    subtotal = sum((service.price for service in services), Decimal("0"))
    reward = db.scalar(select(GameReward).where(
        GameReward.appointment_id == appointment.appointment_id,
    ))
    discount = min(reward.amount, subtotal) if reward else Decimal("0")
    return {
        'appointment_id': appointment.appointment_id,
        'appointment_date': appointment.appointment_date.isoformat(),
        'appointment_time': appointment.appointment_time.strftime("%H:%M"),
        'status': appointment.status,
        'client_id': appointment.client_id,
        'client': public_user(client) if client else None,
        'barber_id': appointment.barber_id,
        'barber': public_user(barber) if barber else None,
        'services': [service_payload(service) for service in services],
        "subtotal": float(subtotal),
        "discount": float(discount),
        "total": float(subtotal - discount),
        'duration_minutes': sum(service.duration_minutes for service in services),
    }


def release_game_reward(db: Session, appointment_id: int) -> None:
    reward = db.scalar(select(GameReward).where(GameReward.appointment_id == appointment_id))
    if reward and reward.redeemed_at is None:
        reward.appointment_id = None


def require_record(record, detail: str = 'Record not found.'):
    if record is None:
        raise HTTPException(status.HTTP_404_NOT_FOUND, detail)
    return record


def get_services(db: Session, ids: list[int]) -> list[Service]:
    services = list(db.scalars(select(Service).where(Service.service_id.in_(ids))))
    if len(set(ids)) != len(services):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'One or more services do not exist.')
    return services


def create_notification(db: Session, user_id: int, kind: str, message: str) -> None:
    from app.infrastructure.models import Notification

    db.add(Notification(user_id=user_id, type=kind, message=message, read=False))
    db.info.setdefault("pending_push_notifications", []).append((user_id, kind, message))


def time_overlaps(start: time, duration: int, other_start: time, other_duration: int) -> bool:
    start_minutes = start.hour * 60 + start.minute
    other_minutes = other_start.hour * 60 + other_start.minute
    return start_minutes < other_minutes + other_duration and start_minutes + duration > other_minutes


def reorder_queue(db: Session) -> None:
    db.flush()
    active_entries = db.scalars(
        select(WaitlistEntry)
        .where(WaitlistEntry.status.in_(("waiting", "assigned", "in_service")))
        .order_by(
            (WaitlistEntry.status != "in_service"),
            WaitlistEntry.created_at,
            WaitlistEntry.queue_entry_id,
        )
        .with_for_update()
    ).all()
    for position, entry in enumerate(active_entries, start=1):
        entry.position = position


def serialize_model(record) -> dict:
    return {
        column.name: getattr(record, column.name)
        for column in record.__table__.columns
    }


def date_value(value: date | str) -> date:
    return value if isinstance(value, date) else date.fromisoformat(value)
