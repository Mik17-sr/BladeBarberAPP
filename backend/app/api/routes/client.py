from datetime import date, datetime, time, timedelta
from decimal import Decimal
from zoneinfo import ZoneInfo

from fastapi import APIRouter, Depends, HTTPException, Query, status
from sqlalchemy import func, select
from sqlalchemy.orm import Session

from app.api.dependencies import get_current_user, require_roles
from app.api.schemas import (
    AppointmentInput,
    PasswordChangeInput,
    ProfileInput,
    QueueInput,
    RescheduleInput,
    ReviewInput,
)
from app.application.common import (
    appointment_payload,
    create_notification,
    get_services,
    public_user,
    reorder_queue,
    release_game_reward,
    require_record,
    service_payload,
    services_for_appointment,
    time_overlaps,
)
from app.core.security import hash_password, verify_password
from app.infrastructure.database import get_db, utc_now
from app.infrastructure.models import (
    ApiToken,
    Barber,
    BarbershopSettings,
    LunchBreak,
    Appointment,
    Client,
    LoyaltyConfiguration,
    QueueConfiguration,
    WaitlistEntry,
    GameReward,
    Schedule,
    Image,
    Wall,
    AvailabilityNotice,
    Post,
    Promotion,
    Review,
    Service,
    LoyaltyCard,
    User,
    appointment_services,
    waitlist_entry_services,
)

router = APIRouter(tags=["Client"])
client_user = require_roles('client')
BUSINESS_TIMEZONE = ZoneInfo("America/Bogota")
ACTIVE_APPOINTMENT_STATUSES = ("pending", "confirmed", "rescheduled")
ACTIVE_QUEUE_STATUSES = ("waiting", "assigned", "in_service")


def _client_id(db: Session, user: User) -> int:
    client = db.get(Client, user.user_id)
    if client is None:
        raise HTTPException(status.HTTP_403_FORBIDDEN, 'This account does not have a client profile.')
    return client.client_id


def _duration(db: Session, appointment: Appointment) -> int:
    return sum(s.duration_minutes for s in services_for_appointment(db, appointment.appointment_id)) or 30


def _available_booking_slots(
    db: Session,
    barber_id: int,
    appointment_date: date,
    duration_minutes: int,
    exclude_appointment_id: int | None = None,
) -> list[time]:
    if duration_minutes < 1:
        return []

    shop = db.scalar(select(BarbershopSettings).limit(1))
    opening = shop.opening_time if shop else time(8)
    closing = shop.closing_time if shop else time(20)
    if shop and not shop.is_open:
        return []

    barber_schedules = db.scalars(
        select(Schedule).where(Schedule.barber_id == barber_id)
    ).all()
    weekday_schedules = [
        schedule for schedule in barber_schedules
        if schedule.weekday == appointment_date.isoweekday()
    ]
    if barber_schedules and not weekday_schedules:
        return []
    intervals = (
        [(schedule.start_time, schedule.end_time) for schedule in weekday_schedules]
        if weekday_schedules else [(opening, closing)]
    )

    lunch_breaks = db.scalars(select(LunchBreak).where(
        LunchBreak.barber_id == barber_id,
        LunchBreak.date == appointment_date,
    )).all()
    appointments = db.scalars(select(Appointment).where(
        Appointment.barber_id == barber_id,
        Appointment.appointment_date == appointment_date,
        Appointment.status.in_(ACTIVE_APPOINTMENT_STATUSES),
        Appointment.appointment_id != exclude_appointment_id
        if exclude_appointment_id is not None else Appointment.appointment_id > 0,
    )).all()

    now = datetime.now(BUSINESS_TIMEZONE).replace(tzinfo=None)
    result: list[time] = []
    for schedule_start, schedule_end in intervals:
        interval_start = max(opening, schedule_start)
        interval_end = min(closing, schedule_end)
        cursor = datetime.combine(appointment_date, interval_start)
        end = datetime.combine(appointment_date, interval_end)
        while cursor + timedelta(minutes=duration_minutes) <= end:
            slot = cursor.time()
            slot_end = (cursor + timedelta(minutes=duration_minutes)).time()
            if appointment_date > now.date() or slot > now.time():
                overlaps_lunch = any(
                    time_overlaps(slot, duration_minutes, block.start_time,
                                  int((datetime.combine(appointment_date, block.end_time) -
                                       datetime.combine(appointment_date, block.start_time)).total_seconds() // 60))
                    for block in lunch_breaks
                )
                overlaps_appointment = any(
                    time_overlaps(
                        slot,
                        duration_minutes,
                        appointment.appointment_time,
                        _duration(db, appointment),
                    )
                    for appointment in appointments
                )
                if not overlaps_lunch and not overlaps_appointment:
                    result.append(slot)
            cursor += timedelta(minutes=30)
    return result


@router.get("/client/profile")
def client_profile(user: User = Depends(client_user)):
    return {"user": public_user(user)}


@router.put("/client/profile")
def update_client_profile(
    payload: ProfileInput,
    db: Session = Depends(get_db),
    user: User = Depends(client_user),
):
    username = payload.username.strip()
    email = str(payload.email).strip().lower()
    duplicate = db.scalar(
        select(User).where(
            User.user_id != user.user_id,
            (User.username == username) | (User.email == email),
        )
    )
    if duplicate:
        raise HTTPException(status.HTTP_409_CONFLICT, 'The username or email is already registered.')
    user.name = payload.name.strip()
    user.username = username
    user.email = email
    user.phone = payload.phone.strip() if payload.phone else None
    db.commit()
    db.refresh(user)
    return {"message": 'Profile updated successfully.', "user": public_user(user)}


@router.put("/client/password")
def update_client_password(
    payload: PasswordChangeInput,
    db: Session = Depends(get_db),
    user: User = Depends(client_user),
):
    if not verify_password(payload.current_password, user.password_hash):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Current password is incorrect.')
    user.password_hash = hash_password(payload.password)
    db.query(ApiToken).filter_by(user_id=user.user_id).update({"revoked": True})
    db.commit()
    return {"message": 'Password updated. Sign in again.'}


@router.get("/client/dashboard")
def client_dashboard(
    db: Session = Depends(get_db), user: User = Depends(client_user)
):
    barbers = db.scalars(
        select(Barber).join(User, User.user_id == Barber.barber_id)
        .where(User.is_active.is_(True))
    ).all()
    publications = db.scalars(select(Post).order_by(Post.date.desc())).all()
    posts = []
    for post in publications:
        images = db.scalars(select(Image).where(Image.post_id == post.post_id)).all()
        posts.append({
            'post_id': post.post_id, 'content': post.content,
            'date': post.date.isoformat(), 'images': [image.image for image in images],
        })
    appointments = db.scalars(
        select(Appointment).where(Appointment.client_id == _client_id(db, user)).order_by(Appointment.appointment_date.desc())
    ).all()
    active_queue = db.scalar(
        select(QueueConfiguration.configuration_id).where(
            QueueConfiguration.active.is_(True),
            QueueConfiguration.start_date <= utc_now(),
            QueueConfiguration.end_date >= utc_now(),
        )
    ) is not None
    return {
        'services': [service_payload(service) for service in db.scalars(select(Service)).all()],
        'barbers': [
            {'barber_id': barber.barber_id, 'username': public_user(db.get(User, barber.barber_id))}
            for barber in barbers
        ],
        'posts': posts,
        'appointments': [appointment_payload(db, appointment) for appointment in appointments],
        'queue_active': active_queue,
    }


@router.get("/queue/me")
def my_queue_entry(
    db: Session = Depends(get_db),
    user: User = Depends(client_user),
):
    client_id = _client_id(db, user)
    now = utc_now()
    active_config = db.scalar(select(QueueConfiguration).where(
        QueueConfiguration.active.is_(True),
        QueueConfiguration.start_date <= now,
        QueueConfiguration.end_date >= now,
    ))
    queue_entries = db.scalars(select(WaitlistEntry).where(
        WaitlistEntry.status.in_(ACTIVE_QUEUE_STATUSES)
    )).all()
    waiting_count = sum(
        entry.status in ("waiting", "assigned") for entry in queue_entries
    )
    entry = db.scalar(
        select(WaitlistEntry)
        .where(
            WaitlistEntry.client_id == client_id,
            WaitlistEntry.status.in_(ACTIVE_QUEUE_STATUSES),
        )
        .order_by(WaitlistEntry.created_at.desc())
    )
    if entry is None:
        return {
            "active": False,
            "entry": None,
            "queue_active": active_config is not None,
            "waiting_count": waiting_count,
            "estimated_wait_minutes": 0,
        }
    entries_ahead = sum(
        other.position < entry.position
        for other in queue_entries
    )
    interval = active_config.service_interval_minutes if active_config else 30
    return {
        "active": True,
        "entry": {
            "queue_entry_id": entry.queue_entry_id,
            "position": entry.position,
            "status": entry.status,
            "barber_id": entry.barber_id,
            "services": [
                service_payload(service)
                for service in db.scalars(
                    select(Service)
                    .join(waitlist_entry_services)
                    .where(waitlist_entry_services.c.queue_entry_id == entry.queue_entry_id)
                ).all()
            ],
        },
        "queue_active": active_config is not None,
        "waiting_count": waiting_count,
        "estimated_wait_minutes": (
            0 if entry.status == "in_service" else entries_ahead * interval
        ),
    }


@router.get("/barbers/{barber_id}/availability")
def barber_availability(
    barber_id: int, db: Session = Depends(get_db), _: User = Depends(client_user)
):
    require_record(db.get(Barber, barber_id))
    schedules = db.scalars(select(Schedule).where(Schedule.barber_id == barber_id)).all()
    appointments = db.scalars(
        select(Appointment).where(
            Appointment.barber_id == barber_id, Appointment.status.in_(['pending', 'confirmed'])
        )
    ).all()
    return {
        'schedules': [
            {'weekday': row.weekday, 'start_time': row.start_time.strftime("%H:%M"),
             'end_time': row.end_time.strftime("%H:%M")} for row in schedules
        ],
        'appointments': [
            {'appointment_id': row.appointment_id, 'date': row.appointment_date.isoformat(),
             'time': row.appointment_time.strftime("%H:%M"), 'duration_minutes': _duration(db, row)}
            for row in appointments
        ],
    }


@router.post("/appointments", status_code=status.HTTP_201_CREATED)
def create_appointment(
    payload: AppointmentInput, db: Session = Depends(get_db), user: User = Depends(client_user)
):
    barber = db.scalar(
        select(Barber).where(Barber.barber_id == payload.barber_id).with_for_update()
    )
    require_record(barber, "Barber not found.")
    if payload.appointment_date < datetime.now(BUSINESS_TIMEZONE).date():
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'The date must be today or later.')
    services = get_services(db, payload.services)
    duration_minutes = sum(service.duration_minutes for service in services)
    if payload.appointment_time not in _available_booking_slots(
        db, payload.barber_id, payload.appointment_date, duration_minutes
    ):
        raise HTTPException(
            status.HTTP_409_CONFLICT,
            "That time is no longer available. Choose another available time.",
        )
    client_id = _client_id(db, user)
    reward = None
    if payload.game_reward_id is not None:
        reward = db.scalar(select(GameReward).where(
            GameReward.id == payload.game_reward_id,
            GameReward.client_id == client_id,
        ).with_for_update())
        if reward is None:
            raise HTTPException(status.HTTP_404_NOT_FOUND, "Game reward not found.")
        if reward.appointment_id is not None or reward.redeemed_at is not None or reward.expires_at <= utc_now():
            raise HTTPException(status.HTTP_409_CONFLICT, "This game reward is no longer available.")
    appointment = Appointment(
        appointment_date=payload.appointment_date,
        appointment_time=payload.appointment_time,
        status='pending',
        client_id=client_id,
        barber_id=payload.barber_id,
    )
    db.add(appointment)
    db.flush()
    db.execute(appointment_services.insert(), [
        {'appointment_id': appointment.appointment_id, 'service_id': service_id}
        for service_id in set(payload.services)
    ])
    if reward is not None:
        reward.appointment_id = appointment.appointment_id
    create_notification(
        db, payload.barber_id, "appointment_created",
        f"{user.name} booked an appointment with you on {payload.appointment_date:%Y-%m-%d} at {payload.appointment_time:%H:%M}.",
    )
    db.commit()
    db.refresh(appointment)
    return {"message": 'Appointment booked successfully.', 'appointment': appointment_payload(db, appointment)}


@router.get("/appointments/{appointment_id}/reschedule")
def appointment_reschedule_info(
    appointment_id: int, db: Session = Depends(get_db), user: User = Depends(client_user)
):
    appointment = require_record(db.get(Appointment, appointment_id), 'Appointment not found.')
    if appointment.client_id != _client_id(db, user) or appointment.status not in ('pending', 'confirmed'):
        raise HTTPException(status.HTTP_404_NOT_FOUND, 'Appointment not found.')
    barbers = db.scalars(
        select(Barber).join(User, User.user_id == Barber.barber_id)
        .where(User.is_active.is_(True))
    ).all()
    return {
        'appointment': appointment_payload(db, appointment),
        'barbers': [
            {'barber_id': row.barber_id, 'username': public_user(db.get(User, row.barber_id))}
            for row in barbers
        ],
    }


@router.put("/appointments/{appointment_id}/reschedule")
def reschedule_appointment(
    appointment_id: int, payload: RescheduleInput, db: Session = Depends(get_db),
    user: User = Depends(client_user),
):
    appointment = require_record(db.get(Appointment, appointment_id), 'Appointment not found.')
    if appointment.client_id != _client_id(db, user) or appointment.status not in ('pending', 'confirmed'):
        raise HTTPException(status.HTTP_404_NOT_FOUND, 'Appointment not found.')
    require_record(db.get(Barber, payload.barber_id), "Barber not found.")
    barber = db.scalar(
        select(Barber).where(Barber.barber_id == payload.barber_id).with_for_update()
    )
    require_record(barber, "Barber not found.")
    if datetime.combine(payload.appointment_date, payload.appointment_time) < datetime.now(BUSINESS_TIMEZONE).replace(tzinfo=None):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'You cannot select a date or time in the past.')
    duration = _duration(db, appointment)
    if payload.appointment_time not in _available_booking_slots(
        db, payload.barber_id, payload.appointment_date, duration, appointment_id
    ):
        raise HTTPException(
            status.HTTP_409_CONFLICT,
            "That time is no longer available. Choose another available time.",
        )
    appointment.barber_id = payload.barber_id
    appointment.appointment_date = payload.appointment_date
    appointment.appointment_time = payload.appointment_time
    appointment.status = 'pending'
    db.commit()
    return {"message": 'Appointment rescheduled and awaiting confirmation.', 'appointment': appointment_payload(db, appointment)}


@router.get("/appointments/available-slots")
def available_slots(
    appointment_date: date,
    barber_id: int,
    appointment_id: int | None = None,
    duration_minutes: int = Query(default=30, ge=1, le=600),
    db: Session = Depends(get_db),
    _: User = Depends(client_user),
):
    require_record(db.get(Barber, barber_id), "Barber not found.")
    slots = _available_booking_slots(
        db, barber_id, appointment_date, duration_minutes, appointment_id
    )
    return [{'time': slot.strftime("%H:%M"), 'available': True} for slot in slots]


@router.patch("/appointments/{appointment_id}/cancel")
def cancel_client_appointment(
    appointment_id: int, db: Session = Depends(get_db), user: User = Depends(client_user)
):
    appointment = require_record(db.get(Appointment, appointment_id), 'Appointment not found.')
    if appointment.client_id != _client_id(db, user) or appointment.status not in ('pending', 'confirmed'):
        raise HTTPException(status.HTTP_404_NOT_FOUND, 'Appointment not found.')
    appointment.status = 'cancelled'
    release_game_reward(db, appointment.appointment_id)
    create_notification(db, appointment.barber_id, 'appointment_cancelled', f"{user.name}'s appointment was cancelled.")
    db.commit()
    return {"message": 'Appointment cancelled successfully.'}


@router.post("/queue/join", status_code=status.HTTP_201_CREATED)
def join_queue(payload: QueueInput, db: Session = Depends(get_db), user: User = Depends(client_user)):
    now = utc_now()
    active = db.scalar(select(QueueConfiguration).where(
        QueueConfiguration.active.is_(True),
        QueueConfiguration.start_date <= now,
        QueueConfiguration.end_date >= now,
    ).with_for_update())
    if active is None:
        raise HTTPException(status.HTTP_403_FORBIDDEN, 'The waiting queue is not active.')
    client_id = _client_id(db, user)
    db.scalar(select(Client).where(Client.client_id == client_id).with_for_update())
    current = db.scalar(select(WaitlistEntry).where(
        WaitlistEntry.client_id == client_id,
        WaitlistEntry.status.in_(['waiting', 'assigned', 'in_service']),
    ))
    if current:
        raise HTTPException(status.HTTP_409_CONFLICT, 'You already have an active queue entry.')
    get_services(db, payload.services)
    turn = WaitlistEntry(client_id=client_id, position=0, status='waiting')
    db.add(turn)
    db.flush()
    db.execute(waitlist_entry_services.insert(), [
        {'queue_entry_id': turn.queue_entry_id, 'service_id': service_id}
        for service_id in set(payload.services)
    ])
    reorder_queue(db)
    db.commit()
    db.refresh(turn)
    return {"message": 'You joined the queue.', 'queue_entry_id': turn.queue_entry_id, 'position': turn.position}


@router.delete("/queue/leave")
def leave_queue(db: Session = Depends(get_db), user: User = Depends(client_user)):
    turn = db.scalar(select(WaitlistEntry).where(
        WaitlistEntry.client_id == _client_id(db, user),
        WaitlistEntry.status.in_(ACTIVE_QUEUE_STATUSES),
    ).with_for_update())
    require_record(turn, "You do not have an active queue entry.")
    if turn.status == "in_service":
        raise HTTPException(
            status.HTTP_409_CONFLICT,
            "You cannot leave the queue while your service is in progress.",
        )
    turn.status = 'cancelled'
    reorder_queue(db)
    db.commit()
    return {"message": 'You left the queue.'}


@router.get("/reviews/appointments/{appointment_id}")
def review_form_data(
    appointment_id: int, db: Session = Depends(get_db), user: User = Depends(client_user)
):
    appointment = require_record(db.get(Appointment, appointment_id), 'Appointment not found.')
    if appointment.client_id != _client_id(db, user) or appointment.status != 'completed':
        raise HTTPException(status.HTTP_403_FORBIDDEN, 'This appointment is not eligible for a review.')
    review = db.scalar(select(Review).where(Review.appointment_id == appointment_id))
    if review:
        raise HTTPException(status.HTTP_409_CONFLICT, 'You have already reviewed this appointment.')
    return {'appointment': appointment_payload(db, appointment)}


@router.post("/reviews/appointments/{appointment_id}", status_code=status.HTTP_201_CREATED)
def create_review(
    appointment_id: int, payload: ReviewInput, db: Session = Depends(get_db),
    user: User = Depends(client_user),
):
    appointment = require_record(db.get(Appointment, appointment_id), 'Appointment not found.')
    if appointment.client_id != _client_id(db, user) or appointment.status != 'completed':
        raise HTTPException(status.HTTP_403_FORBIDDEN, 'This appointment is not eligible for a review.')
    if db.scalar(select(Review).where(Review.appointment_id == appointment_id)):
        raise HTTPException(status.HTTP_409_CONFLICT, 'You have already reviewed this appointment.')
    review = Review(
        appointment_id=appointment_id, client_id=appointment.client_id, barber_id=appointment.barber_id,
        appointment_rating=payload.appointment_rating, service_rating=payload.service_rating,
        result_rating=payload.result_rating, notes=payload.notes,
    )
    db.add(review)
    db.commit()
    return {"message": 'Thank you for your review.', 'review_id': review.review_id}


@router.get("/barbers/{barber_id}/reviews")
def barber_reviews(barber_id: int, db: Session = Depends(get_db), _: User = Depends(client_user)):
    require_record(db.get(Barber, barber_id), "Barber not found.")
    reviews = db.scalars(select(Review).where(Review.barber_id == barber_id)
                         .order_by(Review.created_at.desc())).all()
    average = sum((r.appointment_rating + r.service_rating + r.result_rating) / 3 for r in reviews) / len(reviews) if reviews else 0
    return {
        'barber_id': barber_id,
        'barber': public_user(db.get(User, barber_id)),
        'average_rating': round(average, 2),
        'reviews': [
            {'review_id': r.review_id, 'appointment_id': r.appointment_id, 'appointment_rating': r.appointment_rating,
             'service_rating': r.service_rating, 'result_rating': r.result_rating,
             'average_rating': round((r.appointment_rating + r.service_rating + r.result_rating) / 3, 2),
             'notes': r.notes, "created_at": r.created_at.isoformat()}
            for r in reviews
        ],
    }


@router.get("/appointments/occupied-slots")
def occupied_slots(
    barber_id: int, appointment_date: date, db: Session = Depends(get_db),
    _: User = Depends(client_user),
):
    require_record(db.get(Barber, barber_id), "Barber not found.")
    notices = db.scalars(select(AvailabilityNotice).where(
        AvailabilityNotice.barber_id == barber_id,
        AvailabilityNotice.date == appointment_date,
        AvailabilityNotice.status == 'approved',
    )).all()
    slots = _working_slots()
    if any(notice.type == 'no_show' for notice in notices):
        return [s.strftime("%H:%M") for s in slots]
    occupied = {
        notice.affected_time.strftime("%H:%M")
        for notice in notices
        if notice.affected_time
    }
    appointments = db.scalars(select(Appointment).where(
        Appointment.barber_id == barber_id, Appointment.appointment_date == appointment_date,
        Appointment.status.in_(['pending', 'confirmed']),
    )).all()
    for appointment in appointments:
        for slot in slots:
            if time_overlaps(slot, 30, appointment.appointment_time, _duration(db, appointment)):
                occupied.add(slot.strftime("%H:%M"))
    lunch = db.scalar(select(LunchBreak).where(
        LunchBreak.barber_id == barber_id, LunchBreak.date == appointment_date,
    ))
    if lunch:
        for slot in slots:
            if lunch.start_time <= slot < lunch.end_time:
                occupied.add(slot.strftime("%H:%M"))
    return sorted(occupied)


@router.get("/promotions/active")
def active_promotions(db: Session = Depends(get_db), _: User = Depends(client_user)):
    today = date.today()
    promotions = db.scalars(select(Promotion).where(
        Promotion.active.is_(True),
        Promotion.start_date <= today,
        Promotion.expiration_date >= today,
    ).order_by(Promotion.created_at.desc())).all()
    return [serialize_promo(row) for row in promotions]


def serialize_promo(row: Promotion) -> dict:
    return {
        'promotion_id': row.promotion_id, 'name': row.name, 'description': row.description,
        'terms': row.terms, 'start_date': row.start_date.isoformat(),
        'expiration_date': row.expiration_date.isoformat(), 'active': row.active,
    }


@router.get("/loyalty/me")
def my_loyalty_card(db: Session = Depends(get_db), user: User = Depends(client_user)):
    client_id = _client_id(db, user)
    card = db.scalar(select(LoyaltyCard).where(LoyaltyCard.client_id == client_id))
    settings = {row.key: row.value for row in db.scalars(select(LoyaltyConfiguration)).all()}
    threshold = int(settings.get('visit_threshold', "10"))
    visits = card.accumulated_visits if card else 0
    return {
        'visits': visits,
        'threshold': threshold,
        'benefit_active': bool(card and card.benefit_active),
        'description': settings.get('benefit_description', "Free haircut"),
        'percentage': min(100, round(visits * 100 / threshold)) if threshold else 0,
    }

