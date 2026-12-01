from datetime import date, datetime, time, timedelta
from decimal import Decimal
from zoneinfo import ZoneInfo

from fastapi import APIRouter, Depends, HTTPException, Query, status
from sqlalchemy import func, select
from sqlalchemy.orm import Session

from app.api.dependencies import require_roles
from app.api.schemas import AppointmentStatusInput, ServiceInput
from app.application.common import (
    appointment_payload,
    create_notification,
    get_services,
    public_user,
    reorder_queue,
    release_game_reward,
    require_record,
    serialize_model,
    service_payload,
    services_for_appointment,
)
from app.core.security import hash_password, verify_password
from app.infrastructure.database import get_db, utc_now
from app.infrastructure.models import (
    ApiToken,
    Barber,
    BarbershopSettings,
    LunchBreak,
    Appointment,
    LoyaltyConfiguration,
    QueueConfiguration,
    WaitlistEntry,
    BenefitHistory,
    Image,
    Wall,
    Notification,
    AvailabilityNotice,
    Payment,
    Post,
    AppointmentReschedule,
    Schedule,
    Service,
    LoyaltyCard,
    GameReward,
    User,
    appointment_services,
    waitlist_entry_services,
)

router = APIRouter(tags=["Barber"])
barber_user = require_roles('barber')
prefixed = APIRouter(prefix="/barber", tags=["Barber"])
BUSINESS_TIMEZONE = ZoneInfo("America/Bogota")


def _barber_id(db: Session, user: User) -> int:
    if db.get(Barber, user.user_id) is None:
        raise HTTPException(status.HTTP_403_FORBIDDEN, 'This account does not have a barber profile.')
    return user.user_id


def _history_rows(db: Session, barber_id: int, start: date | None, end: date | None):
    query = select(Appointment).where(Appointment.barber_id == barber_id, Appointment.status == 'completed')
    if start:
        query = query.where(Appointment.appointment_date >= start)
    if end:
        query = query.where(Appointment.appointment_date <= end)
    return db.scalars(query.order_by(Appointment.appointment_date.desc(), Appointment.appointment_time.desc())).all()


def _appointment_list(db: Session, barber_id: int, start: date, end: date):
    rows = db.scalars(select(Appointment).where(
        Appointment.barber_id == barber_id, Appointment.appointment_date.between(start, end)
    ).order_by(Appointment.appointment_date, Appointment.appointment_time)).all()
    return [appointment_payload(db, row) for row in rows]


def _queue_row(db: Session, turn: WaitlistEntry) -> dict:
    services = list(db.scalars(
        select(Service).join(waitlist_entry_services, Service.service_id == waitlist_entry_services.c.service_id)
        .where(waitlist_entry_services.c.queue_entry_id == turn.queue_entry_id)
    ))
    user = db.get(User, turn.client_id)
    return {
        'queue_entry_id': turn.queue_entry_id, 'position': turn.position, 'status': turn.status,
        'client_id': turn.client_id, 'client': public_user(user) if user else None,
        'barber_id': turn.barber_id, 'appointment_id': turn.appointment_id,
        'services': [service_payload(service) for service in services],
        "created_at": turn.created_at.isoformat(),
    }


def _get_or_create_card(db: Session, client_id: int) -> LoyaltyCard:
    card = db.scalar(select(LoyaltyCard).where(LoyaltyCard.client_id == client_id))
    if card is None:
        card = LoyaltyCard(client_id=client_id, accumulated_visits=0, benefit_active=False)
        db.add(card)
        db.flush()
    return card


def _loyalty_settings(db: Session) -> tuple[int, str]:
    settings = {row.key: row.value for row in db.scalars(select(LoyaltyConfiguration)).all()}
    return int(settings.get('visit_threshold', "10")), settings.get('benefit_description', "Free haircut")


def _complete_visit(db: Session, client_id: int, redeem: bool) -> None:
    card = _get_or_create_card(db, client_id)
    threshold, description = _loyalty_settings(db)
    if redeem and card.benefit_active:
        db.add(BenefitHistory(
            loyalty_card_id=card.id, benefit_type=description, applied_at=utc_now()
        ))
        card.accumulated_visits = max(0, card.accumulated_visits - threshold)
        card.benefit_active = False
        card.benefit_date = None
        create_notification(db, client_id, 'loyalty', 'Your loyalty benefit was redeemed.')
    else:
        card.accumulated_visits += 1
        if card.accumulated_visits >= threshold and not card.benefit_active:
            card.benefit_active = True
            card.benefit_date = date.today()
            create_notification(db, client_id, 'loyalty', f"Congratulations! You have earned: {description}.")


@router.get("/barber/dashboard")
def barber_dashboard(db: Session = Depends(get_db), user: User = Depends(barber_user)):
    barber_id = _barber_id(db, user)
    today = date.today()
    week_start = today - timedelta(days=today.weekday())
    week_end = week_start + timedelta(days=6)
    appointments_today = _appointment_list(db, barber_id, today, today)
    week = _appointment_list(db, barber_id, week_start, week_end)
    news = db.scalars(select(AvailabilityNotice).where(
        AvailabilityNotice.barber_id == barber_id
    ).order_by(AvailabilityNotice.created_at.desc()).limit(10)).all()
    return {
        'appointments_by_week': week,
        'appointments_today': appointments_today,
        'appointments_to_serve': [row for row in appointments_today if row['status'] in ('confirmed', 'rescheduled')],
        'appointments_today_count': len(appointments_today),
        'availability_notices': [serialize_model(row) for row in news],
        'services': [service_payload(row) for row in db.scalars(select(Service)).all()],
    }


@prefixed.get("/profile")
def barber_profile(user: User = Depends(barber_user)):
    return {
        "user": {
            **public_user(user),
            "specialty": user.specialty,
            "bio": user.bio,
        }
    }


@prefixed.put("/profile")
def update_profile(payload: dict, db: Session = Depends(get_db), user: User = Depends(barber_user)):
    fields = {
        'name': 'name',
        "email": "email",
        'phone': 'phone',
        'specialty': 'specialty',
        "bio": "bio",
    }
    for field, attribute in fields.items():
        if field in payload:
            setattr(user, attribute, payload[field])
    db.commit()
    return {"message": 'Profile updated.', "user": public_user(user)}


@prefixed.put("/password")
def update_password(payload: dict, db: Session = Depends(get_db), user: User = Depends(barber_user)):
    if not verify_password(str(payload.get("current_password", "")), user.password_hash):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Current password is incorrect.')
    new_password = str(payload.get("password", ""))
    if len(new_password) < 8 or new_password != payload.get("password_confirmation"):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'The new password is invalid.')
    user.password_hash = hash_password(new_password)
    db.query(ApiToken).filter_by(user_id=user.user_id).update({"revoked": True})
    db.commit()
    return {"message": 'Password updated. Sign in again.'}


@prefixed.delete("/posts/{id}")
def delete_own_post(id: int, db: Session = Depends(get_db), user: User = Depends(barber_user)):
    post = require_record(db.get(Post, id), "Post not found.")
    wall = db.get(Wall, post.wall_id)
    if wall is None or wall.user_id != user.user_id:
        raise HTTPException(status.HTTP_403_FORBIDDEN, 'You cannot delete this post.')
    for image in db.scalars(select(Image).where(Image.post_id == id)).all():
        db.delete(image)
    db.delete(post)
    db.commit()
    return {"message": 'Post deleted.'}


@prefixed.get("/schedule")
def agenda(
    week_start: date | None = None, selected_date: date | None = None,
    db: Session = Depends(get_db), user: User = Depends(barber_user),
):
    barber_id = _barber_id(db, user)
    today = date.today()
    selected_week_start = week_start or (today - timedelta(days=today.weekday()))
    selected_week_start -= timedelta(days=selected_week_start.weekday())
    week_end = selected_week_start + timedelta(days=6)
    selected_day = selected_date or today
    today_rows = _appointment_list(db, barber_id, selected_day, selected_day)
    appointments_week = _appointment_list(db, barber_id, selected_week_start, week_end)
    weekly_schedule = db.scalars(
        select(Schedule).where(Schedule.barber_id == barber_id).order_by(Schedule.weekday)
    ).all()
    lunch = db.scalar(select(LunchBreak).where(
        LunchBreak.barber_id == barber_id, LunchBreak.date == selected_day
    ))
    notices = db.scalars(select(AvailabilityNotice).where(
        AvailabilityNotice.barber_id == barber_id
    ).order_by(AvailabilityNotice.created_at.desc()).limit(10)).all()
    return {
        'appointments_by_week': appointments_week, 'appointments_for_day': today_rows, 'appointments_today': today_rows,
        'appointments_to_serve': [row for row in today_rows if row['status'] in ('confirmed', 'rescheduled')],
        'weekly_schedule': [
            {
                'weekday': row.weekday,
                'start_time': row.start_time.strftime("%H:%M"),
                'end_time': row.end_time.strftime("%H:%M"),
            }
            for row in weekly_schedule
        ],
        'week_start': selected_week_start.isoformat(), 'week_end': week_end.isoformat(),
        'date_filter': selected_day.isoformat(), 'appointments_today_count': len(today_rows),
        'today_lunch_block': serialize_model(lunch) if lunch else None,
        'availability_notices': [serialize_model(row) for row in notices],
        'services': [service_payload(row) for row in db.scalars(select(Service)).all()],
    }


@prefixed.get("/team")
def barber_team(db: Session = Depends(get_db), user: User = Depends(barber_user)):
    _barber_id(db, user)
    completed_appointments = (
        select(func.count(Appointment.appointment_id))
        .where(
            Appointment.barber_id == User.user_id,
            Appointment.status == 'completed',
        )
        .correlate(User)
        .scalar_subquery()
    )
    rows = db.execute(
        select(
            User.user_id,
            User.name,
            User.specialty,
            User.photo,
            completed_appointments.label("completed_appointments"),
        )
        .join(Barber, Barber.barber_id == User.user_id)
        .where(User.is_active.is_(True))
        .order_by(User.name)
    ).all()
    return {
        "barbers": [
            {
                "user_id": row.user_id,
                "name": row.name,
                "specialty": row.specialty,
                "photo": row.photo,
                "completed_appointments": row.completed_appointments,
            }
            for row in rows
        ]
    }


@prefixed.get("/shop")
def barber_shop(db: Session = Depends(get_db), _: User = Depends(barber_user)):
    settings = db.scalar(select(BarbershopSettings).limit(1))
    if settings is None:
        return {
            "business_name": "BladeBarber",
            "opening_time": "08:00",
            "closing_time": "20:00",
            "is_open": True,
        }
    return {
        "business_name": settings.business_name,
        "opening_time": settings.opening_time.strftime("%H:%M"),
        "closing_time": settings.closing_time.strftime("%H:%M"),
        "is_open": settings.is_open,
    }


@prefixed.patch("/appointments/{appointment_id}/status")
def update_appointment_state(
    appointment_id: int, payload: AppointmentStatusInput, db: Session = Depends(get_db),
    user: User = Depends(barber_user),
):
    barber_id = _barber_id(db, user)
    appointment = require_record(db.get(Appointment, appointment_id), 'Appointment not found.')
    if appointment.barber_id != barber_id:
        raise HTTPException(status.HTTP_404_NOT_FOUND, 'Appointment not found.')
    appointment.status = payload.status
    if payload.status == 'confirmed':
        create_notification(db, appointment.client_id, 'appointment_approved', 'Your appointment was confirmed.')
    elif payload.status == 'cancelled':
        release_game_reward(db, appointment.appointment_id)
        create_notification(db, appointment.client_id, 'appointment_cancelled', 'Your appointment was cancelled.')
    db.commit()
    return {"message": 'Status updated.', 'appointment': appointment_payload(db, appointment)}


@prefixed.delete("/appointments/{appointment_id}")
def cancel_appointment(
    appointment_id: int, db: Session = Depends(get_db), user: User = Depends(barber_user)
):
    barber_id = _barber_id(db, user)
    appointment = require_record(db.get(Appointment, appointment_id), 'Appointment not found.')
    if appointment.barber_id != barber_id:
        raise HTTPException(status.HTTP_404_NOT_FOUND, 'Appointment not found.')
    appointment.status = 'cancelled'
    release_game_reward(db, appointment.appointment_id)
    create_notification(db, appointment.client_id, 'appointment_cancelled', 'Your appointment was cancelled by the barber.')
    db.commit()
    return {"message": 'Appointment cancelled.'}


@prefixed.get("/appointments/to-serve")
def appointments_to_serve(db: Session = Depends(get_db), user: User = Depends(barber_user)):
    rows = db.scalars(select(Appointment).where(
        Appointment.barber_id == _barber_id(db, user),
        Appointment.appointment_date == date.today(),
        Appointment.status.in_(['confirmed', 'rescheduled']),
    ).order_by(Appointment.appointment_time)).all()
    return [appointment_payload(db, row) for row in rows]


@prefixed.post("/appointments/{id}/complete")
def complete_appointment(
    id: int, payload: dict, db: Session = Depends(get_db), user: User = Depends(barber_user)
):
    appointment = require_record(db.get(Appointment, id), 'Appointment not found.')
    if appointment.barber_id != _barber_id(db, user):
        raise HTTPException(status.HTTP_404_NOT_FOUND, 'Appointment not found.')
    if appointment.status == 'completed':
        return {"message": 'This appointment has already been completed.'}
    if appointment.status not in ('confirmed', 'rescheduled'):
        raise HTTPException(status.HTTP_409_CONFLICT, 'This appointment cannot be completed in its current state.')
    services = services_for_appointment(db, id)
    subtotal = sum((service.price for service in services), Decimal("0"))
    reward = db.scalar(select(GameReward).where(
        GameReward.appointment_id == id,
    ).with_for_update())
    discount = min(reward.amount, subtotal) if reward else Decimal("0")
    total = subtotal - discount
    if reward:
        reward.redeemed_at = utc_now()
    payment = Payment(
        appointment_id=id, amount=total, payment_method=str(payload.get('payment_method', "Cash")),
        payment_date=utc_now(),
    )
    appointment.status = 'completed'
    db.add(payment)
    _complete_visit(db, appointment.client_id, bool(payload.get("redeem_benefit", False)))
    create_notification(db, appointment.client_id, 'appointment_approved', 'Your appointment is complete. Thank you for visiting!')
    db.commit()
    return {
        "message": "Appointment completed and payment recorded.",
        "subtotal": float(subtotal),
        "discount": float(discount),
        "amount": float(total),
    }


@prefixed.get("/queue")
def queue(db: Session = Depends(get_db), user: User = Depends(barber_user)):
    _barber_id(db, user)
    turns = db.scalars(select(WaitlistEntry).where(
        WaitlistEntry.status.in_(['waiting', 'assigned', 'in_service'])
    ).order_by(WaitlistEntry.position)).all()
    active_config = db.scalar(select(QueueConfiguration).where(
        QueueConfiguration.active.is_(True),
        QueueConfiguration.start_date <= utc_now(),
        QueueConfiguration.end_date >= utc_now(),
    ))
    waiting_count = sum(t.status in ('waiting', 'assigned') for t in turns)
    return {
        'queue': [_queue_row(db, turn) for turn in turns],
        'queue_entries': [_queue_row(db, turn) for turn in turns],
        'queue_count': waiting_count,
        'queue_active': serialize_model(active_config) if active_config else None,
    }


@prefixed.post("/queue/{id}/start")
def start_queue_service(id: int, db: Session = Depends(get_db), user: User = Depends(barber_user)):
    barber_id = _barber_id(db, user)
    db.scalar(
        select(Barber).where(Barber.barber_id == barber_id).with_for_update()
    )
    turn = db.scalar(
        select(WaitlistEntry)
        .where(WaitlistEntry.queue_entry_id == id)
        .with_for_update()
    )
    turn = require_record(turn, "Queue entry not found.")
    if turn.status not in ('waiting', 'assigned'):
        raise HTTPException(status.HTTP_409_CONFLICT, 'This queue entry cannot be started.')
    if turn.barber_id is not None and turn.barber_id != barber_id:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Queue entry not found.")
    active_service = db.scalar(select(WaitlistEntry).where(
        WaitlistEntry.barber_id == barber_id,
        WaitlistEntry.status == "in_service",
    ))
    if active_service is not None:
        raise HTTPException(
            status.HTTP_409_CONFLICT,
            "Finish the current service before starting another queue entry.",
        )
    next_turn = db.scalar(
        select(WaitlistEntry)
        .where(WaitlistEntry.status.in_(("waiting", "assigned")))
        .order_by(WaitlistEntry.created_at, WaitlistEntry.queue_entry_id)
        .with_for_update()
    )
    if next_turn and next_turn.queue_entry_id != turn.queue_entry_id:
        raise HTTPException(
            status.HTTP_409_CONFLICT,
            "Serve the next queue entry first.",
        )
    now = datetime.now(BUSINESS_TIMEZONE).replace(tzinfo=None)
    appointment = Appointment(
        client_id=turn.client_id, barber_id=barber_id,
        appointment_date=date.today(), appointment_time=now.time().replace(second=0, microsecond=0),
        status='confirmed',
    )
    db.add(appointment)
    db.flush()
    db.execute(appointment_services.insert(), [
        {'appointment_id': appointment.appointment_id, 'service_id': row.service_id}
        for row in db.scalars(
            select(Service).join(waitlist_entry_services, Service.service_id == waitlist_entry_services.c.service_id)
            .where(waitlist_entry_services.c.queue_entry_id == id)
        )
    ])
    turn.barber_id, turn.appointment_id, turn.status = barber_id, appointment.appointment_id, 'in_service'
    reorder_queue(db)
    db.commit()
    return {"message": "Service started.", 'appointment': appointment_payload(db, appointment)}


@prefixed.post("/queue/{id}/finish")
def finish_queue_service(id: int, payload: dict, db: Session = Depends(get_db), user: User = Depends(barber_user)):
    barber_id = _barber_id(db, user)
    db.scalar(
        select(Barber).where(Barber.barber_id == barber_id).with_for_update()
    )
    turn = db.scalar(
        select(WaitlistEntry)
        .where(WaitlistEntry.queue_entry_id == id)
        .with_for_update()
    )
    turn = require_record(turn, "Queue entry not found.")
    if turn.status != 'in_service':
        raise HTTPException(status.HTTP_409_CONFLICT, 'This queue entry is not in service.')
    if turn.barber_id != barber_id:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Queue entry not found.")
    if not payload.get('payment_method'):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'payment_method is required.')
    services = list(db.scalars(
        select(Service).join(waitlist_entry_services, Service.service_id == waitlist_entry_services.c.service_id)
        .where(waitlist_entry_services.c.queue_entry_id == id)
    ))
    total = sum((service.price for service in services), Decimal("0"))
    appointment = db.get(Appointment, turn.appointment_id) if turn.appointment_id else None
    if appointment is None:
        raise HTTPException(status.HTTP_409_CONFLICT, "Queue entry has no active appointment.")
    db.add(Payment(appointment_id=appointment.appointment_id, amount=total,
                payment_method=payload['payment_method'], payment_date=utc_now()))
    appointment.status = 'completed'
    _complete_visit(db, appointment.client_id, False)
    turn.status = 'completed'
    reorder_queue(db)
    db.commit()
    return {"message": 'Service completed and payment recorded.', 'amount': float(total)}


@prefixed.post("/queue/{id}/cancel")
def cancel_queue_turn(id: int, db: Session = Depends(get_db), user: User = Depends(barber_user)):
    barber_id = _barber_id(db, user)
    turn = db.scalar(
        select(WaitlistEntry)
        .where(WaitlistEntry.queue_entry_id == id)
        .with_for_update()
    )
    turn = require_record(turn, "Queue entry not found.")
    if turn.status not in ('waiting', 'assigned', 'in_service'):
        raise HTTPException(status.HTTP_409_CONFLICT, "This queue entry is already closed.")
    if turn.barber_id is not None and turn.barber_id != barber_id:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Queue entry not found.")
    if turn.appointment_id and db.get(Appointment, turn.appointment_id):
        appointment = db.get(Appointment, turn.appointment_id)
        appointment.status = 'cancelled'
        release_game_reward(db, appointment.appointment_id)
        create_notification(
            db, appointment.client_id, 'appointment_cancelled',
            'Your queue service was cancelled by the barber.',
        )
    turn.status = 'no_show'
    reorder_queue(db)
    db.commit()
    return {"message": 'Queue entry cancelled due to a no-show.'}


@prefixed.post("/services", status_code=status.HTTP_201_CREATED)
def create_barber_service(payload: ServiceInput, db: Session = Depends(get_db), _: User = Depends(barber_user)):
    service = Service(**payload.model_dump())
    db.add(service)
    db.commit()
    db.refresh(service)
    return {"message": 'Service created.', 'service': service_payload(service)}


@prefixed.patch("/appointments/{id}/reschedule")
def barber_reschedule(
    id: int, payload: dict, db: Session = Depends(get_db), user: User = Depends(barber_user)
):
    appointment = require_record(db.get(Appointment, id), 'Appointment not found.')
    if appointment.barber_id != _barber_id(db, user):
        raise HTTPException(status.HTTP_404_NOT_FOUND, 'Appointment not found.')
    try:
        new_time = datetime.fromisoformat(payload["new_time"])
        reason = str(payload["reschedule_reason"])
    except (KeyError, ValueError, TypeError) as exc:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'new_time and reschedule_reason are required.') from exc
    if not reason.strip() or len(reason) > 500:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Invalid reason.')
    db.add(AppointmentReschedule(
        appointment_id=id, barber_id=appointment.barber_id,
        original_time=datetime.combine(appointment.appointment_date, appointment.appointment_time),
        new_time=new_time, reason=reason,
    ))
    appointment.appointment_date, appointment.appointment_time = new_time.date(), new_time.time()
    appointment.status = 'rescheduled'
    db.commit()
    return {"message": 'Appointment rescheduled.', 'appointment': appointment_payload(db, appointment)}


@prefixed.post("/lunch-blocks")
def register_lunch(payload: dict, db: Session = Depends(get_db), user: User = Depends(barber_user)):
    barber_id = _barber_id(db, user)
    try:
        day = date.fromisoformat(payload['date'])
        start = time.fromisoformat(payload['start_time'])
    except (KeyError, ValueError, TypeError) as exc:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'date and start_time are required.') from exc
    if day < date.today() or start not in (time(12), time(13)):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Invalid lunch date or time.')
    block = db.scalar(select(LunchBreak).where(
        LunchBreak.barber_id == barber_id, LunchBreak.date == day
    ))
    if block is None:
        block = LunchBreak(
            barber_id=barber_id, date=day, start_time=start,
            end_time=(datetime.combine(day, start) + timedelta(hours=1)).time(),
            automatic=False,
        )
        db.add(block)
    else:
        block.start_time = start
        block.end_time = (datetime.combine(day, start) + timedelta(hours=1)).time()
        block.automatic = False
        block.source_appointment_id = None
    db.commit()
    return {"message": 'Lunch break recorded.', 'lunch_break': serialize_model(block)}


@prefixed.post("/availability-notices", status_code=status.HTTP_201_CREATED)
def register_availability_notice(
    payload: dict, db: Session = Depends(get_db), user: User = Depends(barber_user)
):
    try:
        day = date.fromisoformat(payload['date'])
        kind = str(payload['type'])
        reason = str(payload['reason'])
        affected = time.fromisoformat(payload['affected_time']) if payload.get('affected_time') else None
    except (KeyError, ValueError, TypeError) as exc:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Invalid availability notice details.') from exc
    if kind not in ('no_show', 'advance_cancellation', "other") or len(reason) < 10 or len(reason) > 600:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Invalid type or reason.')
    if affected and kind == 'advance_cancellation':
        for appointment in db.scalars(select(Appointment).where(
            Appointment.barber_id == user.user_id, Appointment.appointment_date == day,
            Appointment.appointment_time == affected, Appointment.status.in_(['pending', 'confirmed']),
        )).all():
            appointment.status = 'cancelled'
            release_game_reward(db, appointment.appointment_id)
            create_notification(
                db, appointment.client_id, 'appointment_cancelled',
                'Your appointment was cancelled due to a barber availability notice.',
            )
    notice = AvailabilityNotice(
        barber_id=_barber_id(db, user), date=day, type=kind,
        reason=reason, affected_time=affected, status='pending',
    )
    db.add(notice)
    db.commit()
    return {
        "message": "Availability notice submitted and awaiting approval.",
        "availability_notice": serialize_model(notice),
    }


@prefixed.get("/history")
def barber_history(
    start_date: date | None = None, end_date: date | None = None,
    page: int = Query(1, ge=1), db: Session = Depends(get_db),
    user: User = Depends(barber_user),
):
    barber_id = _barber_id(db, user)
    rows = _history_rows(db, barber_id, start_date, end_date)
    page_rows = rows[(page - 1) * 15:page * 15]
    all_completed = _history_rows(db, barber_id, None, None)
    total_income = Decimal("0")
    total_services = 0
    for row in all_completed:
        services = services_for_appointment(db, row.appointment_id)
        total_income += sum((service.price for service in services), Decimal("0"))
        total_services += len(services)
    return {
        "data": [appointment_payload(db, row) for row in page_rows],
        "page": page, "per_page": 15, "total": len(rows),
        "stats": {'appointment_count': len(all_completed), 'total_revenue': float(total_income),
                  'service_count': total_services},
    }

router.include_router(prefixed)
