from datetime import date, datetime, time, timedelta
from decimal import Decimal

from fastapi import APIRouter, Depends, HTTPException, Query, status
from sqlalchemy import func, select
from sqlalchemy.orm import Session

from app.api.dependencies import require_roles
from app.api.schemas import (
    CommissionConfigurationInput,
    ExpenseInput,
    LoyaltyConfigurationInput,
    QueueConfigurationInput,
    InventoryAdjustmentInput,
    InventoryQuantityInput,
    InventoryInput,
    InventoryUpdateInput,
    AvailabilityNoticeDecisionInput,
    BarberCreateInput,
    PromotionInput,
    ServiceInput,
)
from app.application.common import (
    appointment_payload,
    create_notification,
    get_services,
    public_user,
    release_game_reward,
    require_record,
    serialize_model,
    service_payload,
    services_for_appointment,
)
from app.core.security import hash_password
from app.infrastructure.database import get_db, utc_now
from app.infrastructure.models import (
    Administrator,
    ApiToken,
    Barber,
    Appointment,
    Commission,
    BarbershopSettings,
    CommissionConfiguration,
    LoyaltyConfiguration,
    Expense,
    QueueConfiguration,
    Schedule,
    InventoryItem,
    InventoryMovement,
    AvailabilityNotice,
    Payment,
    Promotion,
    Service,
    LoyaltyCard,
    User,
    appointment_services,
)

router = APIRouter(prefix="/admin", tags=["Administration"])
admin_user = require_roles("admin")
WEEKDAYS = {
    "monday": 1,
    "tuesday": 2,
    "wednesday": 3,
    "thursday": 4,
    "friday": 5,
    "saturday": 6,
    "sunday": 7,
}


def _schedule_entry(day_name: str, hours: dict, barber_id: int) -> Schedule | None:
    weekday = WEEKDAYS.get(day_name.casefold())
    start = hours.get("start_time")
    end = hours.get("end_time")
    if weekday is None or not start or not end:
        return None
    return Schedule(
        barber_id=barber_id,
        weekday=weekday,
        start_time=time.fromisoformat(start),
        end_time=time.fromisoformat(end),
    )


@router.get("/dashboard")
def dashboard(db: Session = Depends(get_db), _: User = Depends(admin_user)):
    today = date.today()
    start = today - timedelta(days=today.weekday())
    end = start + timedelta(days=6)
    appointments = db.scalars(select(Appointment).where(Appointment.appointment_date.between(start, end))).all()
    barbers = db.scalars(select(Barber)).all()
    users = {u.user_id: u for u in db.scalars(select(User)).all()}
    settings = db.scalar(select(BarbershopSettings).limit(1))
    return {
        'settings': serialize_model(settings) if settings else None,
        'barbers': [
            {'barber_id': b.barber_id, 'username': public_user(users[b.barber_id])}
            for b in barbers if b.barber_id in users
        ],
        'services': [service_payload(s) for s in db.scalars(select(Service)).all()],
        'appointments_by_week': [appointment_payload(db, c) for c in appointments],
        'pending_notices': db.scalar(select(func.count()).select_from(AvailabilityNotice)
                                          .where(AvailabilityNotice.status == 'pending')) or 0,
        'promotions': [serialize_model(p) for p in db.scalars(select(Promotion)).all()],
    }


@router.get("/profile")
def admin_profile(user: User = Depends(admin_user)):
    return {"user": public_user(user)}


@router.put("/profile")
def update_admin_profile(
    payload: dict, db: Session = Depends(get_db), user: User = Depends(admin_user)
):
    for field in ('name', "email", 'username', 'phone'):
        if field in payload:
            setattr(user, field, payload[field])
    db.commit()
    return {"message": 'Profile updated successfully.', "user": public_user(user)}


@router.put("/password")
def update_admin_password(
    payload: dict, db: Session = Depends(get_db), user: User = Depends(admin_user)
):
    from app.core.security import verify_password

    if not verify_password(str(payload.get("current_password", "")), user.password_hash):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Current password is incorrect.')
    password = str(payload.get("password", ""))
    if len(password) < 8 or password != payload.get("password_confirmation"):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'The new password is invalid.')
    user.password_hash = hash_password(password)
    db.query(ApiToken).filter_by(user_id=user.user_id).update({"revoked": True})
    db.commit()
    return {"message": 'Password updated. Sign in again.'}


@router.post("/barbers", status_code=status.HTTP_201_CREATED)
def create_barber(
    payload: BarberCreateInput,
    db: Session = Depends(get_db),
    _: User = Depends(admin_user),
):
    email = str(payload.email).strip().lower()
    username = payload.username.strip()
    if not payload.name.strip() or not username:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Barber details are incomplete.')
    if db.scalar(select(User).where(
        (User.email == email) | (User.username == username)
    )):
        raise HTTPException(status.HTTP_409_CONFLICT, 'Email or username is already registered.')
    user = User(
        name=payload.name.strip(), email=email, username=username,
        phone=payload.phone.strip() if payload.phone and payload.phone.strip() else None,
        password_hash=hash_password(payload.password),
        role='barber', is_active=True,
    )
    db.add(user)
    db.flush()
    db.add(Barber(barber_id=user.user_id))
    for day_name, hours in payload.schedules.items():
        schedule = _schedule_entry(day_name, hours, user.user_id)
        if schedule:
            db.add(schedule)
    db.commit()
    return {"message": 'Barber registered.', 'barber': public_user(user)}


@router.patch("/barbers/{id}/status")
def toggle_barber(id: int, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    require_record(db.get(Barber, id), "Barber not found.")
    user = require_record(db.get(User, id))
    user.is_active = not user.is_active
    db.commit()
    return {
        "message": "Barber activated." if user.is_active else "Barber deactivated.",
        "is_active": user.is_active,
    }


@router.get("/schedules/{barber_id}")
def barber_schedule(barber_id: int, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    require_record(db.get(Barber, barber_id), "Barber not found.")
    rows = db.scalars(
        select(Schedule).where(Schedule.barber_id == barber_id).order_by(Schedule.weekday)
    ).all()
    return {
        "barber_id": barber_id,
        "schedules": [
            {
                "weekday": row.weekday,
                "start_time": row.start_time.strftime("%H:%M"),
                "end_time": row.end_time.strftime("%H:%M"),
            }
            for row in rows
        ],
    }


@router.put("/schedules")
def update_schedule(payload: dict, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    barber_id = payload.get('barber_id')
    require_record(db.get(Barber, barber_id), "Barber not found.")
    db.query(Schedule).filter_by(barber_id=barber_id).delete()
    for day_name, hours in (payload.get('schedules') or {}).items():
        schedule = _schedule_entry(day_name, hours, barber_id)
        if schedule:
            db.add(schedule)
    db.commit()
    return {"message": 'Schedule updated.'}


@router.patch("/barbershop/status")
def toggle_barbershop(db: Session = Depends(get_db), _: User = Depends(admin_user)):
    settings = db.scalar(select(BarbershopSettings).limit(1))
    if settings is None:
        settings = BarbershopSettings(
            business_name="BladeBarber", opening_time=time(8), closing_time=time(20), is_open=True
        )
        db.add(settings)
        db.flush()
    settings.is_open = not settings.is_open
    db.commit()
    return {
        "message": "Barbershop opened." if settings.is_open else "Barbershop closed.",
        "is_open": settings.is_open,
    }


@router.put("/barbershop")
def update_barbershop(payload: dict, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    name = str(payload.get('business_name', "")).strip()
    try:
        opens = time.fromisoformat(payload['opening_time'])
        closes = time.fromisoformat(payload['closing_time'])
    except (KeyError, ValueError, TypeError) as exc:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Invalid schedule.') from exc
    if not name or closes <= opens:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Invalid name or schedule.')
    settings = db.scalar(select(BarbershopSettings).limit(1))
    if settings is None:
        settings = BarbershopSettings(
            business_name=name, opening_time=opens, closing_time=closes, is_open=True
        )
        db.add(settings)
    else:
        settings.business_name, settings.opening_time, settings.closing_time = name, opens, closes
    db.commit()
    return {"message": 'Configuration saved.', 'settings': serialize_model(settings)}


@router.post("/services", status_code=status.HTTP_201_CREATED)
def create_service(payload: ServiceInput, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    service = Service(**payload.model_dump())
    db.add(service)
    db.commit()
    db.refresh(service)
    return {"message": 'Service created.', 'service': service_payload(service)}


@router.delete("/services/{id}")
def delete_service(id: int, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    service = require_record(db.get(Service, id), "Service not found.")
    db.delete(service)
    db.commit()
    return {"message": 'Service deleted.'}


@router.get("/availability-notices")
def availability_notices(db: Session = Depends(get_db), _: User = Depends(admin_user)):
    rows = db.scalars(
        select(AvailabilityNotice).order_by(
            AvailabilityNotice.created_at.desc()
        )
    ).all()
    return [
        {
            **serialize_model(row),
            "barber": public_user(db.get(User, row.barber_id)),
        }
        for row in rows
    ]


@router.post("/queue/configuration")
def activate_queue(payload: QueueConfigurationInput, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    if payload.start_date < utc_now() - timedelta(minutes=5):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'The start date cannot be in the past.')
    db.query(QueueConfiguration).filter(QueueConfiguration.active.is_(True)).update({'active': False})
    settings = QueueConfiguration(**payload.model_dump(), active=True)
    db.add(settings)
    db.commit()
    return {"message": 'Queue scheduled.', 'configuration': serialize_model(settings)}


@router.get("/queue/configuration")
def queue_configuration(db: Session = Depends(get_db), _: User = Depends(admin_user)):
    settings = db.scalar(
        select(QueueConfiguration)
        .where(QueueConfiguration.active.is_(True))
        .order_by(QueueConfiguration.created_at.desc())
    )
    return {"configuration": serialize_model(settings) if settings else None}


@router.post("/queue/deactivate")
def deactivate_queue(db: Session = Depends(get_db), _: User = Depends(admin_user)):
    db.query(QueueConfiguration).filter(QueueConfiguration.active.is_(True)).update({'active': False})
    db.commit()
    return {"message": 'Queue deactivated.'}


@router.patch("/availability-notices/{id}/respond")
def respond_availability_notice(
    id: int, payload: AvailabilityNoticeDecisionInput, db: Session = Depends(get_db),
    user: User = Depends(admin_user),
):
    notice = require_record(db.get(AvailabilityNotice, id), "Availability notice not found.")
    notice.status = payload.decision
    notice.approved_by = user.user_id
    if payload.decision == 'approved':
        query = db.query(Appointment).filter(
            Appointment.barber_id == notice.barber_id, Appointment.appointment_date == notice.date,
            Appointment.status.in_(['pending', 'confirmed']),
        )
        if notice.type == 'advance_cancellation' and notice.affected_time:
            query = query.filter(Appointment.appointment_time == notice.affected_time)
        elif notice.type != 'no_show':
            query = None
        if query is not None:
            for appointment in query.all():
                appointment.status = 'cancelled'
                release_game_reward(db, appointment.appointment_id)
                create_notification(db, appointment.client_id, 'appointment_cancelled', 'Your appointment was cancelled due to an availability notice.')
    db.commit()
    return {
        "message": f"Availability notice {payload.decision}.",
        "status": notice.status,
    }


@router.post("/promotions", status_code=status.HTTP_201_CREATED)
def create_promotion(payload: PromotionInput, db: Session = Depends(get_db), user: User = Depends(admin_user)):
    promotion = Promotion(**payload.model_dump(), created_by=user.user_id, active=True)
    db.add(promotion)
    db.commit()
    db.refresh(promotion)
    return {"message": 'Promotion created.', 'promotion': serialize_model(promotion)}


@router.put("/promotions/{id}")
def update_promotion(id: int, payload: PromotionInput, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    promotion = require_record(db.get(Promotion, id), "Promotion not found.")
    for key, value in payload.model_dump().items():
        setattr(promotion, key, value)
    db.commit()
    return {"message": 'Promotion updated.', 'promotion': serialize_model(promotion)}


@router.patch("/promotions/{id}/status")
def toggle_promotion(id: int, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    promotion = require_record(db.get(Promotion, id), "Promotion not found.")
    promotion.active = not promotion.active
    db.commit()
    return {"message": 'Promotion activated.' if promotion.active else 'Promotion deactivated.', 'active': promotion.active}


@router.get("/barber-history")
def barber_history(
    barber_id: int | None = None, start_date: date | None = None,
    end_date: date | None = None, page: int = Query(1, ge=1),
    db: Session = Depends(get_db), _: User = Depends(admin_user),
):
    query = select(Appointment).where(Appointment.status == 'completed')
    if barber_id:
        query = query.where(Appointment.barber_id == barber_id)
    if start_date:
        query = query.where(Appointment.appointment_date >= start_date)
    if end_date:
        query = query.where(Appointment.appointment_date <= end_date)
    rows = db.scalars(query.order_by(Appointment.appointment_date.desc()).offset((page - 1) * 20).limit(20)).all()
    total = db.scalar(select(func.count()).select_from(Appointment).where(Appointment.status == 'completed')) or 0
    return {"data": [appointment_payload(db, row) for row in rows], "page": page, "per_page": 20, "total": total}


@router.get("/loyalty")
def loyalty_config(db: Session = Depends(get_db), _: User = Depends(admin_user)):
    settings = {row.key: row.value for row in db.scalars(select(LoyaltyConfiguration)).all()}
    cards = db.scalars(select(LoyaltyCard).order_by(LoyaltyCard.accumulated_visits.desc())).all()
    return {
        'visit_threshold': int(settings.get('visit_threshold', "10")),
        'benefit_description': settings.get('benefit_description', "Free haircut"),
        'loyalty_cards': [
            {
                **serialize_model(row),
                'client': public_user(user) if (user := db.get(User, row.client_id)) else None,
            }
            for row in cards
        ],
    }


@router.put("/loyalty/configuration")
def update_loyalty_config(payload: LoyaltyConfigurationInput, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    for key, value in {
        'visit_threshold': str(payload.visit_threshold),
        'benefit_description': payload.benefit_description,
    }.items():
        row = db.scalar(select(LoyaltyConfiguration).where(LoyaltyConfiguration.key == key))
        if row:
            row.value = value
        else:
            db.add(LoyaltyConfiguration(key=key, value=value))
    db.commit()
    return {"message": 'Loyalty settings updated.'}


@router.post("/loyalty/{client_id}/redeem")
def redeem_loyalty(client_id: int, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    card = db.scalar(select(LoyaltyCard).where(LoyaltyCard.client_id == client_id))
    if not card or not card.benefit_active:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'The client has no active benefit.')
    card.benefit_active = False
    card.accumulated_visits = 0
    card.benefit_date = None
    db.commit()
    return {"message": 'Benefit redeemed.'}


@router.get("/reports")
def reports(
    start_date: date | None = None, end_date: date | None = None,
    db: Session = Depends(get_db), _: User = Depends(admin_user),
):
    start, end = start_date or date.today().replace(day=1), end_date or date.today()
    completed = db.scalars(select(Appointment).where(
        Appointment.status == 'completed', Appointment.appointment_date.between(start, end)
    )).all()
    payments = db.scalars(select(Payment).join(Appointment, Appointment.appointment_id == Payment.appointment_id).where(
        Appointment.status == 'completed', Appointment.appointment_date.between(start, end)
    )).all()
    revenues = {}
    for payment in payments:
        appointment = db.get(Appointment, payment.appointment_id)
        key = appointment.appointment_date.isoformat()
        revenues[key] = revenues.get(key, Decimal("0")) + payment.amount
    return {
        'start_date': start.isoformat(), 'end_date': end.isoformat(),
        'total_revenue': float(sum(revenues.values(), Decimal("0"))),
        'appointment_count': len(completed),
        'average_ticket': round(float(sum(revenues.values(), Decimal("0"))) / len(completed), 2) if completed else 0,
        'daily_revenue': [{'date': key, "total": float(value)} for key, value in sorted(revenues.items())],
        'popular_services': _service_report(db, start, end),
    }


def _service_report(db: Session, start: date, end: date) -> list[dict]:
    result = []
    for service in db.scalars(select(Service)).all():
        count = db.scalar(
            select(func.count()).select_from(appointment_services.join(Appointment, appointment_services.c.appointment_id == Appointment.appointment_id))
            .where(appointment_services.c.service_id == service.service_id,
                   Appointment.status == 'completed', Appointment.appointment_date.between(start, end))
        ) or 0
        if count:
            result.append({'name': service.name, 'frequency': count,
                           'total_revenue': float(service.price * count)})
    return sorted(result, key=lambda row: row['frequency'], reverse=True)


@router.get("/income")
def incomes(
    start_date: date | None = None, end_date: date | None = None,
    barber_id: int | None = None, page: int = Query(1, ge=1),
    db: Session = Depends(get_db), _: User = Depends(admin_user),
):
    start, end = start_date or date.today().replace(day=1), end_date or date.today()
    query = select(Payment).join(Appointment, Appointment.appointment_id == Payment.appointment_id).where(Appointment.appointment_date.between(start, end))
    if barber_id:
        query = query.where(Appointment.barber_id == barber_id)
    payments = db.scalars(query.order_by(Payment.payment_date.desc()).offset((page - 1) * 20).limit(20)).all()
    total_amount = db.scalar(select(func.coalesce(func.sum(Payment.amount), 0)).join(
        Appointment, Appointment.appointment_id == Payment.appointment_id
    ).where(Appointment.appointment_date.between(start, end))) or 0
    return {
        "data": [serialize_model(p) for p in payments],
        'summary': {"total": float(total_amount), 'appointment_count': len(payments),
                    'average_ticket': float(total_amount) / len(payments) if payments else 0},
        "page": page, "per_page": 20,
    }


@router.get("/inventory")
def inventory_list(db: Session = Depends(get_db), _: User = Depends(admin_user)):
    return [serialize_model(row) for row in db.scalars(select(InventoryItem).order_by(InventoryItem.name)).all()]


@router.post("/inventory", status_code=status.HTTP_201_CREATED)
def create_inventory_item(payload: InventoryInput, db: Session = Depends(get_db), user: User = Depends(admin_user)):
    item = InventoryItem(**payload.model_dump(), low_stock_alert=payload.current_quantity <= payload.minimum_quantity)
    db.add(item)
    db.flush()
    db.add(InventoryMovement(
        inventory_item_id=item.id, type='stock_in', quantity=payload.current_quantity,
        reason="Initial stock", recorded_by=user.user_id,
    ))
    db.commit()
    return {"message": 'Inventory item created.', 'inventory_item': serialize_model(item)}


def _stock_move(db: Session, item: InventoryItem, amount: Decimal, kind: str, reason: str, user: User):
    if kind == 'stock_out' and amount > item.current_quantity:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'The quantity exceeds available stock.')
    if kind == 'stock_in':
        item.current_quantity += amount
    elif kind == 'stock_out':
        item.current_quantity -= amount
    else:
        item.current_quantity = amount
    item.low_stock_alert = item.current_quantity <= item.minimum_quantity
    db.add(InventoryMovement(
        inventory_item_id=item.id, type=kind, quantity=amount, reason=reason,
        recorded_by=user.user_id,
    ))


@router.post("/inventory/{id}/stock-in")
def inventory_in(id: int, payload: InventoryQuantityInput, db: Session = Depends(get_db), user: User = Depends(admin_user)):
    item = require_record(db.get(InventoryItem, id), "Inventory item not found.")
    _stock_move(db, item, payload.quantity, 'stock_in', payload.reason or "Manual restock", user)
    db.commit()
    return {"message": 'Stock updated.', 'inventory_item': serialize_model(item)}


@router.post("/inventory/{id}/stock-out")
def inventory_out(id: int, payload: InventoryQuantityInput, db: Session = Depends(get_db), user: User = Depends(admin_user)):
    item = require_record(db.get(InventoryItem, id), "Inventory item not found.")
    _stock_move(db, item, payload.quantity, 'stock_out', payload.reason or "Manual stock removal", user)
    db.commit()
    return {"message": 'Stock removal recorded.', 'inventory_item': serialize_model(item)}


@router.post("/inventory/{id}/adjust")
def inventory_adjust(id: int, payload: InventoryAdjustmentInput, db: Session = Depends(get_db), user: User = Depends(admin_user)):
    item = require_record(db.get(InventoryItem, id), "Inventory item not found.")
    _stock_move(db, item, payload.new_quantity, 'adjustment', payload.reason or "Manual adjustment", user)
    db.commit()
    return {"message": 'Inventory adjusted.', 'inventory_item': serialize_model(item)}


@router.put("/inventory/{id}")
def update_inventory(id: int, payload: InventoryUpdateInput, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    item = require_record(db.get(InventoryItem, id), "Inventory item not found.")
    for key, value in payload.model_dump().items():
        setattr(item, key, value)
    item.low_stock_alert = item.current_quantity <= item.minimum_quantity
    db.commit()
    return {"message": 'Inventory item updated.', 'inventory_item': serialize_model(item)}


@router.delete("/inventory/{id}")
def delete_inventory(id: int, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    item = require_record(db.get(InventoryItem, id), "Inventory item not found.")
    db.delete(item)
    db.commit()
    return {"message": 'Inventory item deleted.'}


@router.get("/inventory/{id}/movements")
def inventory_movements(id: int, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    require_record(db.get(InventoryItem, id), "Inventory item not found.")
    movements = db.scalars(select(InventoryMovement).where(
        InventoryMovement.inventory_item_id == id
    ).order_by(InventoryMovement.created_at.desc())).all()
    return [
        {'type': row.type, 'quantity': float(row.quantity), 'reason': row.reason,
         'username': (db.get(User, row.recorded_by).name if row.recorded_by and db.get(User, row.recorded_by) else "System"),
         'date': row.created_at.isoformat()}
        for row in movements
    ]


@router.get("/expenses")
def expenses(
    start_date: date | None = None, end_date: date | None = None,
    category: str | None = None, page: int = Query(1, ge=1),
    db: Session = Depends(get_db), _: User = Depends(admin_user),
):
    query = select(Expense)
    if start_date:
        query = query.where(Expense.date >= start_date)
    if end_date:
        query = query.where(Expense.date <= end_date)
    if category:
        query = query.where(Expense.category == category)
    rows = db.scalars(query.order_by(Expense.date.desc()).offset((page - 1) * 20).limit(20)).all()
    return {"data": [serialize_model(row) for row in rows], "page": page, "per_page": 20}


@router.post("/expenses", status_code=status.HTTP_201_CREATED)
def create_expense(payload: ExpenseInput, db: Session = Depends(get_db), user: User = Depends(admin_user)):
    expense = Expense(**payload.model_dump(), recorded_by=user.user_id)
    db.add(expense)
    db.commit()
    db.refresh(expense)
    return {"message": 'Expense recorded.', 'expense': serialize_model(expense)}


@router.put("/expenses/{id}")
def update_expense(id: int, payload: ExpenseInput, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    expense = require_record(db.get(Expense, id), "Expense not found.")
    for key, value in payload.model_dump().items():
        setattr(expense, key, value)
    db.commit()
    return {"message": 'Expense updated.', 'expense': serialize_model(expense)}


@router.delete("/expenses/{id}")
def delete_expense(id: int, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    expense = require_record(db.get(Expense, id), "Expense not found.")
    db.delete(expense)
    db.commit()
    return {"message": 'Expense deleted.'}


@router.get("/commissions")
def commissions(
    start_date: date | None = None, end_date: date | None = None,
    barber_id: int | None = None, db: Session = Depends(get_db),
    _: User = Depends(admin_user),
):
    query = select(Commission)
    if start_date:
        query = query.where(Commission.date >= start_date)
    if end_date:
        query = query.where(Commission.date <= end_date)
    if barber_id:
        query = query.where(Commission.barber_id == barber_id)
    rows = db.scalars(query.order_by(Commission.date.desc())).all()
    return [serialize_model(row) for row in rows]


@router.get("/commissions/configuration")
def commission_configurations(db: Session = Depends(get_db), _: User = Depends(admin_user)):
    rows = db.scalars(
        select(CommissionConfiguration).order_by(
            CommissionConfiguration.effective_from.desc()
        )
    ).all()
    return [serialize_model(row) for row in rows]


@router.post("/commissions/configuration", status_code=status.HTTP_201_CREATED)
def create_commission_config(payload: CommissionConfigurationInput, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    if payload.effective_until and payload.effective_until < payload.effective_from:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Invalid effective date range.')
    if payload.service_id:
        require_record(db.get(Service, payload.service_id), "Service not found.")
    settings = CommissionConfiguration(**payload.model_dump())
    db.add(settings)
    db.commit()
    return {"message": 'Commission settings saved.', 'configuration': serialize_model(settings)}


@router.delete("/commissions/configuration/{id}")
def delete_commission_config(id: int, db: Session = Depends(get_db), _: User = Depends(admin_user)):
    settings = require_record(db.get(CommissionConfiguration, id), "Commission configuration not found.")
    db.delete(settings)
    db.commit()
    return {"message": 'Configuration deleted.'}


@router.post("/commissions/calculate")
def calculate_commissions(
    payload: dict, db: Session = Depends(get_db), _: User = Depends(admin_user)
):
    try:
        start = date.fromisoformat(payload['start_date'])
        end = date.fromisoformat(payload['end_date'])
    except (KeyError, ValueError, TypeError) as exc:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Provide valid start_date and end_date values.') from exc
    if end < start:
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, 'Invalid date range.')
    appointments = db.scalars(select(Appointment).where(
        Appointment.status == 'completed', Appointment.appointment_date.between(start, end)
    )).all()
    count = 0
    for appointment in appointments:
        if db.scalar(select(Commission).where(Commission.appointment_id == appointment.appointment_id)):
            continue
        services = services_for_appointment(db, appointment.appointment_id)
        base_amount = sum((service.price for service in services), Decimal("0"))
        rates = []
        for service in services:
            settings = db.scalar(select(CommissionConfiguration).where(
                CommissionConfiguration.service_id == service.service_id,
                CommissionConfiguration.effective_from <= appointment.appointment_date,
                (CommissionConfiguration.effective_until.is_(None)) |
                (CommissionConfiguration.effective_until >= appointment.appointment_date),
            ).order_by(CommissionConfiguration.effective_from.desc()).limit(1))
            if settings:
                rates.append((service.price, settings.percentage, settings.id))
        if not rates:
            rates = [(base_amount, Decimal("10"), None)]
        total_commission = sum((amount * rate / 100 for amount, rate, _ in rates), Decimal("0"))
        weighted_rate = (total_commission * 100 / base_amount) if base_amount else Decimal("0")
        db.add(Commission(
            barber_id=appointment.barber_id, appointment_id=appointment.appointment_id,
            commission_configuration_id=rates[0][2], base_amount=base_amount, percentage=weighted_rate,
            commission_amount=total_commission, date=appointment.appointment_date,
        ))
        count += 1
    db.commit()
    return {'calculated_count': count}

