from datetime import date, datetime, time
from decimal import Decimal

from sqlalchemy import Boolean, CheckConstraint, Date, DateTime, ForeignKey, Integer, Numeric, String, Table, Text, Time, Column, UniqueConstraint
from sqlalchemy.orm import Mapped, mapped_column

from app.infrastructure.database import Base, utc_now


class TimestampMixin:
    created_at: Mapped[datetime] = mapped_column(DateTime, default=utc_now)
    updated_at: Mapped[datetime] = mapped_column(DateTime, default=utc_now, onupdate=utc_now)


class User(TimestampMixin, Base):
    __tablename__ = 'users'
    user_id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    name: Mapped[str] = mapped_column(String(120), nullable=False)
    email: Mapped[str] = mapped_column(String(255), unique=True, index=True, nullable=False)
    username: Mapped[str] = mapped_column(String(50), unique=True, index=True, nullable=False)
    phone: Mapped[str | None] = mapped_column(String(30))
    password_hash: Mapped[str] = mapped_column(String(255), nullable=False)
    role: Mapped[str] = mapped_column(String(20), default='client', nullable=False)
    is_active: Mapped[bool] = mapped_column(Boolean, default=True, nullable=False)
    photo: Mapped[str | None] = mapped_column(String(255))
    specialty: Mapped[str | None] = mapped_column(String(120))
    bio: Mapped[str | None] = mapped_column(Text)


class Client(TimestampMixin, Base):
    __tablename__ = 'clients'
    client_id: Mapped[int] = mapped_column(ForeignKey('users.user_id', ondelete="CASCADE"), primary_key=True)


class Barber(TimestampMixin, Base):
    __tablename__ = 'barbers'
    barber_id: Mapped[int] = mapped_column(ForeignKey('users.user_id', ondelete="CASCADE"), primary_key=True)


class Administrator(TimestampMixin, Base):
    __tablename__ = 'administrators'
    administrator_id: Mapped[int] = mapped_column(ForeignKey('users.user_id', ondelete="CASCADE"), primary_key=True)


class Schedule(TimestampMixin, Base):
    __tablename__ = 'schedules'
    schedule_id: Mapped[int] = mapped_column(primary_key=True)
    barber_id: Mapped[int] = mapped_column(ForeignKey('barbers.barber_id', ondelete="CASCADE"), nullable=False)
    weekday: Mapped[int] = mapped_column(Integer, nullable=False)
    start_time: Mapped[time] = mapped_column(Time, nullable=False)
    end_time: Mapped[time] = mapped_column(Time, nullable=False)


class Service(TimestampMixin, Base):
    __tablename__ = 'services'
    service_id: Mapped[int] = mapped_column(primary_key=True)
    name: Mapped[str] = mapped_column(String(100), nullable=False)
    description: Mapped[str | None] = mapped_column(Text)
    price: Mapped[Decimal] = mapped_column(Numeric(10, 2), nullable=False)
    duration_minutes: Mapped[int] = mapped_column(Integer, nullable=False, default=30)


class Profile(TimestampMixin, Base):
    __tablename__ = 'profiles'
    profile_id: Mapped[int] = mapped_column(primary_key=True)
    user_id: Mapped[int] = mapped_column(ForeignKey('users.user_id', ondelete="CASCADE"), nullable=False)
    description: Mapped[str] = mapped_column(String(255), nullable=False)
    photo: Mapped[str] = mapped_column(String(255), nullable=False)


class BarbershopSettings(TimestampMixin, Base):
    __tablename__ = "barbershop_settings"
    configuration_id: Mapped[int] = mapped_column(primary_key=True)
    business_name: Mapped[str] = mapped_column(String(100), default="BladeBarber")
    opening_time: Mapped[time] = mapped_column(Time, default=time(8))
    closing_time: Mapped[time] = mapped_column(Time, default=time(20))
    is_open: Mapped[bool] = mapped_column(Boolean, default=True)


class ScheduleEntry(Base):
    __tablename__ = 'schedule_entries'
    schedule_entry_id: Mapped[int] = mapped_column(primary_key=True)
    barber_id: Mapped[int] = mapped_column(ForeignKey('barbers.barber_id', ondelete="CASCADE"), nullable=False)
    date: Mapped[date] = mapped_column(Date, nullable=False)
    time: Mapped[time] = mapped_column(Time, nullable=False)
    status: Mapped[str] = mapped_column(String(30), default='pending', nullable=False)


barber_services = Table(
    "barber_services",
    Base.metadata,
    Column('barber_id', ForeignKey('barbers.barber_id', ondelete="CASCADE"), primary_key=True),
    Column('service_id', ForeignKey('services.service_id', ondelete="CASCADE"), primary_key=True),
)


schedule_entry_services = Table(
    "schedule_entry_services",
    Base.metadata,
    Column('schedule_entry_id', ForeignKey('schedule_entries.schedule_entry_id', ondelete="CASCADE"), primary_key=True),
    Column('service_id', ForeignKey('services.service_id', ondelete="CASCADE"), primary_key=True),
)


class Appointment(TimestampMixin, Base):
    __tablename__ = 'appointments'
    appointment_id: Mapped[int] = mapped_column(primary_key=True)
    appointment_date: Mapped[date] = mapped_column(Date, nullable=False)
    appointment_time: Mapped[time] = mapped_column(Time, nullable=False)
    status: Mapped[str] = mapped_column(String(30), default='pending', nullable=False)
    client_id: Mapped[int] = mapped_column(ForeignKey('clients.client_id', ondelete="CASCADE"), nullable=False)
    barber_id: Mapped[int] = mapped_column(ForeignKey('barbers.barber_id', ondelete="CASCADE"), nullable=False)


class GameReward(TimestampMixin, Base):
    __tablename__ = "game_rewards"
    __table_args__ = (UniqueConstraint("appointment_id", name="uq_game_rewards_appointment_id"),)

    id: Mapped[int] = mapped_column(primary_key=True)
    client_id: Mapped[int] = mapped_column(ForeignKey("clients.client_id", ondelete="CASCADE"), nullable=False, index=True)
    amount: Mapped[Decimal] = mapped_column(Numeric(10, 2), nullable=False)
    expires_at: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    appointment_id: Mapped[int | None] = mapped_column(
        ForeignKey("appointments.appointment_id", ondelete="SET NULL")
    )
    redeemed_at: Mapped[datetime | None] = mapped_column(DateTime)


class BarberGameRound(Base):
    __tablename__ = "barber_game_rounds"
    __table_args__ = (
        UniqueConstraint("client_id", "play_date", name="uq_barber_game_rounds_client_date"),
        UniqueConstraint("reward_id", name="uq_barber_game_rounds_reward_id"),
    )

    id: Mapped[int] = mapped_column(primary_key=True)
    client_id: Mapped[int] = mapped_column(ForeignKey("clients.client_id", ondelete="CASCADE"), nullable=False)
    play_date: Mapped[date] = mapped_column(Date, nullable=False)
    objects_json: Mapped[str] = mapped_column(Text, nullable=False)
    started_at: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    expires_at: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    completed_at: Mapped[datetime | None] = mapped_column(DateTime)
    score: Mapped[int | None] = mapped_column(Integer)
    won: Mapped[bool | None] = mapped_column(Boolean)
    reward_id: Mapped[int | None] = mapped_column(
        ForeignKey("game_rewards.id", ondelete="SET NULL")
    )


class BarberSlotSpin(TimestampMixin, Base):
    __tablename__ = "barber_slot_spins"
    __table_args__ = (
        CheckConstraint("spin_number BETWEEN 1 AND 3", name="ck_barber_slot_spins_number"),
        UniqueConstraint(
            "client_id", "play_date", "spin_number",
            name="uq_barber_slot_spins_client_date_number",
        ),
        UniqueConstraint("reward_id", name="uq_barber_slot_spins_reward_id"),
    )

    id: Mapped[int] = mapped_column(primary_key=True)
    client_id: Mapped[int] = mapped_column(
        ForeignKey("clients.client_id", ondelete="CASCADE"), nullable=False
    )
    play_date: Mapped[date] = mapped_column(Date, nullable=False)
    spin_number: Mapped[int] = mapped_column(Integer, nullable=False)
    symbols_json: Mapped[str] = mapped_column(Text, nullable=False)
    reward_id: Mapped[int | None] = mapped_column(
        ForeignKey("game_rewards.id", ondelete="SET NULL")
    )


appointment_services = Table(
    "appointment_services",
    Base.metadata,
    Column('appointment_id', ForeignKey('appointments.appointment_id', ondelete="CASCADE"), primary_key=True),
    Column('service_id', ForeignKey('services.service_id', ondelete="CASCADE"), primary_key=True),
)


class Payment(TimestampMixin, Base):
    __tablename__ = 'payments'
    payment_id: Mapped[int] = mapped_column(primary_key=True)
    appointment_id: Mapped[int | None] = mapped_column(ForeignKey('appointments.appointment_id', ondelete="SET NULL"), unique=True)
    amount: Mapped[Decimal] = mapped_column(Numeric(10, 2), nullable=False)
    payment_method: Mapped[str | None] = mapped_column(String(50))
    payment_date: Mapped[datetime] = mapped_column(DateTime, default=utc_now)


class Wall(TimestampMixin, Base):
    __tablename__ = 'walls'
    wall_id: Mapped[int] = mapped_column(primary_key=True)
    user_id: Mapped[int] = mapped_column(ForeignKey('users.user_id', ondelete="CASCADE"), unique=True)


class Post(TimestampMixin, Base):
    __tablename__ = 'posts'
    post_id: Mapped[int] = mapped_column(primary_key=True)
    wall_id: Mapped[int] = mapped_column(ForeignKey('walls.wall_id', ondelete="CASCADE"), nullable=False)
    content: Mapped[str] = mapped_column(Text, nullable=False)
    date: Mapped[date] = mapped_column(Date, nullable=False)


class Image(TimestampMixin, Base):
    __tablename__ = 'images'
    image_id: Mapped[int] = mapped_column(primary_key=True)
    post_id: Mapped[int] = mapped_column(ForeignKey('posts.post_id', ondelete="CASCADE"), nullable=False)
    image: Mapped[str | None] = mapped_column(String(255))


class QueueConfiguration(TimestampMixin, Base):
    __tablename__ = 'queue_configurations'
    configuration_id: Mapped[int] = mapped_column(primary_key=True)
    start_date: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    end_date: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    active: Mapped[bool] = mapped_column(Boolean, default=False)
    service_interval_minutes: Mapped[int] = mapped_column(Integer, default=30)


class WaitlistEntry(TimestampMixin, Base):
    __tablename__ = 'waitlist_entries'
    queue_entry_id: Mapped[int] = mapped_column(primary_key=True)
    client_id: Mapped[int] = mapped_column(ForeignKey('clients.client_id'), nullable=False)
    barber_id: Mapped[int | None] = mapped_column(ForeignKey('barbers.barber_id'))
    appointment_id: Mapped[int | None] = mapped_column(ForeignKey('appointments.appointment_id', ondelete="SET NULL"))
    position: Mapped[int] = mapped_column(Integer, nullable=False)
    status: Mapped[str] = mapped_column(String(30), default='waiting')


waitlist_entry_services = Table(
    "waitlist_entry_services",
    Base.metadata,
    Column('queue_entry_id', ForeignKey('waitlist_entries.queue_entry_id', ondelete="CASCADE"), primary_key=True),
    Column('service_id', ForeignKey('services.service_id'), primary_key=True),
)


class AppointmentReschedule(TimestampMixin, Base):
    __tablename__ = 'appointment_reschedules'
    id: Mapped[int] = mapped_column(primary_key=True)
    appointment_id: Mapped[int] = mapped_column(ForeignKey('appointments.appointment_id', ondelete="CASCADE"), nullable=False)
    barber_id: Mapped[int] = mapped_column(ForeignKey('barbers.barber_id'), nullable=False)
    original_time: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    new_time: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    reason: Mapped[str] = mapped_column(String(500), nullable=False)


class LunchBreak(TimestampMixin, Base):
    __tablename__ = 'lunch_breaks'
    __table_args__ = (UniqueConstraint('barber_id', 'date'),)
    id: Mapped[int] = mapped_column(primary_key=True)
    barber_id: Mapped[int] = mapped_column(ForeignKey('barbers.barber_id', ondelete="CASCADE"), nullable=False)
    date: Mapped[date] = mapped_column(Date, nullable=False)
    start_time: Mapped[time] = mapped_column(Time, nullable=False)
    end_time: Mapped[time] = mapped_column(Time, nullable=False)
    automatic: Mapped[bool] = mapped_column(Boolean, default=False)
    source_appointment_id: Mapped[int | None] = mapped_column(ForeignKey('appointments.appointment_id', ondelete="SET NULL"))


class AvailabilityNotice(TimestampMixin, Base):
    __tablename__ = 'availability_notices'
    id: Mapped[int] = mapped_column(primary_key=True)
    barber_id: Mapped[int] = mapped_column(ForeignKey('barbers.barber_id', ondelete="CASCADE"), nullable=False)
    date: Mapped[date] = mapped_column(Date, nullable=False)
    type: Mapped[str] = mapped_column(String(40), nullable=False)
    reason: Mapped[str] = mapped_column(String(600), nullable=False)
    affected_time: Mapped[time | None] = mapped_column(Time)
    status: Mapped[str] = mapped_column(String(20), default='pending')
    approved_by: Mapped[int | None] = mapped_column(ForeignKey('users.user_id', ondelete="SET NULL"))


class Review(TimestampMixin, Base):
    __tablename__ = 'reviews'
    review_id: Mapped[int] = mapped_column(primary_key=True)
    appointment_id: Mapped[int] = mapped_column(ForeignKey('appointments.appointment_id', ondelete="CASCADE"), unique=True)
    client_id: Mapped[int] = mapped_column(ForeignKey('clients.client_id'), nullable=False)
    barber_id: Mapped[int] = mapped_column(ForeignKey('barbers.barber_id'), nullable=False)
    appointment_rating: Mapped[int] = mapped_column(Integer, nullable=False)
    service_rating: Mapped[int] = mapped_column(Integer, nullable=False)
    result_rating: Mapped[int] = mapped_column(Integer, nullable=False)
    notes: Mapped[str | None] = mapped_column(Text)


class Promotion(TimestampMixin, Base):
    __tablename__ = 'promotions'
    promotion_id: Mapped[int] = mapped_column(primary_key=True)
    name: Mapped[str] = mapped_column(String(120), nullable=False)
    description: Mapped[str] = mapped_column(Text, nullable=False)
    terms: Mapped[str | None] = mapped_column(Text)
    start_date: Mapped[date] = mapped_column(Date, nullable=False)
    expiration_date: Mapped[date] = mapped_column(Date, nullable=False)
    active: Mapped[bool] = mapped_column(Boolean, default=True)
    created_by: Mapped[int | None] = mapped_column(ForeignKey('users.user_id', ondelete="SET NULL"))


class LoyaltyCard(TimestampMixin, Base):
    __tablename__ = 'loyalty_cards'
    id: Mapped[int] = mapped_column(primary_key=True)
    client_id: Mapped[int] = mapped_column(ForeignKey('clients.client_id', ondelete="CASCADE"), unique=True)
    accumulated_visits: Mapped[int] = mapped_column(Integer, default=0)
    benefit_active: Mapped[bool] = mapped_column(Boolean, default=False)
    benefit_date: Mapped[date | None] = mapped_column(Date)


class BenefitHistory(TimestampMixin, Base):
    __tablename__ = 'benefit_history'
    id: Mapped[int] = mapped_column(primary_key=True)
    loyalty_card_id: Mapped[int] = mapped_column(ForeignKey('loyalty_cards.id', ondelete="CASCADE"), nullable=False)
    benefit_type: Mapped[str] = mapped_column(String(120), nullable=False)
    applied_at: Mapped[datetime] = mapped_column(DateTime, default=utc_now)


class Notification(TimestampMixin, Base):
    __tablename__ = 'notifications'
    id: Mapped[int] = mapped_column(primary_key=True)
    user_id: Mapped[int] = mapped_column(ForeignKey('users.user_id', ondelete="CASCADE"), nullable=False, index=True)
    type: Mapped[str] = mapped_column(String(50), default="general")
    message: Mapped[str] = mapped_column(Text, nullable=False)
    read: Mapped[bool] = mapped_column(Boolean, default=False)


class LoyaltyConfiguration(Base):
    __tablename__ = 'loyalty_configurations'
    id: Mapped[int] = mapped_column(primary_key=True)
    key: Mapped[str] = mapped_column(String(120), unique=True, nullable=False)
    value: Mapped[str] = mapped_column(String(255), nullable=False)


class CommissionConfiguration(TimestampMixin, Base):
    __tablename__ = 'commission_configurations'
    id: Mapped[int] = mapped_column(primary_key=True)
    service_id: Mapped[int | None] = mapped_column(ForeignKey('services.service_id', ondelete="SET NULL"))
    percentage: Mapped[Decimal] = mapped_column(Numeric(5, 2), default=10)
    effective_from: Mapped[date] = mapped_column(Date, nullable=False)
    effective_until: Mapped[date | None] = mapped_column(Date)


class Commission(TimestampMixin, Base):
    __tablename__ = 'commissions'
    id: Mapped[int] = mapped_column(primary_key=True)
    barber_id: Mapped[int] = mapped_column(ForeignKey('barbers.barber_id', ondelete="CASCADE"), nullable=False)
    appointment_id: Mapped[int] = mapped_column(ForeignKey('appointments.appointment_id', ondelete="CASCADE"), unique=True)
    commission_configuration_id: Mapped[int | None] = mapped_column(ForeignKey('commission_configurations.id', ondelete="SET NULL"))
    base_amount: Mapped[Decimal] = mapped_column(Numeric(10, 2), nullable=False)
    percentage: Mapped[Decimal] = mapped_column(Numeric(5, 2), nullable=False)
    commission_amount: Mapped[Decimal] = mapped_column(Numeric(10, 2), nullable=False)
    date: Mapped[date] = mapped_column(Date, nullable=False)


class InventoryItem(TimestampMixin, Base):
    __tablename__ = 'inventory_items'
    id: Mapped[int] = mapped_column(primary_key=True)
    name: Mapped[str] = mapped_column(String(120), nullable=False)
    unit: Mapped[str] = mapped_column(String(40), default="unit")
    current_quantity: Mapped[Decimal] = mapped_column(Numeric(10, 2), default=0)
    minimum_quantity: Mapped[Decimal] = mapped_column(Numeric(10, 2), default=1)
    description: Mapped[str | None] = mapped_column(Text)
    low_stock_alert: Mapped[bool] = mapped_column(Boolean, default=False)


class InventoryMovement(TimestampMixin, Base):
    __tablename__ = 'inventory_movements'
    id: Mapped[int] = mapped_column(primary_key=True)
    inventory_item_id: Mapped[int] = mapped_column(ForeignKey('inventory_items.id', ondelete="CASCADE"), nullable=False)
    type: Mapped[str] = mapped_column(String(20), nullable=False)
    quantity: Mapped[Decimal] = mapped_column(Numeric(10, 2), nullable=False)
    reason: Mapped[str | None] = mapped_column(String(200))
    recorded_by: Mapped[int | None] = mapped_column(ForeignKey('users.user_id', ondelete="SET NULL"))
    appointment_id: Mapped[int | None] = mapped_column(ForeignKey('appointments.appointment_id', ondelete="SET NULL"))


class Expense(TimestampMixin, Base):
    __tablename__ = 'expenses'
    id: Mapped[int] = mapped_column(primary_key=True)
    category: Mapped[str] = mapped_column(String(80), nullable=False)
    description: Mapped[str] = mapped_column(String(300), nullable=False)
    amount: Mapped[Decimal] = mapped_column(Numeric(12, 2), nullable=False)
    date: Mapped[date] = mapped_column(Date, nullable=False)
    supplier: Mapped[str | None] = mapped_column(String(150))
    recorded_by: Mapped[int | None] = mapped_column(ForeignKey('users.user_id', ondelete="SET NULL"))


class ApiToken(Base):
    __tablename__ = "api_tokens"
    id: Mapped[int] = mapped_column(primary_key=True)
    token_id: Mapped[str] = mapped_column(String(64), unique=True, index=True, nullable=False)
    user_id: Mapped[int] = mapped_column(ForeignKey('users.user_id', ondelete="CASCADE"), nullable=False)
    expires_at: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    revoked: Mapped[bool] = mapped_column(Boolean, default=False)


class DeviceToken(TimestampMixin, Base):
    __tablename__ = "device_tokens"
    id: Mapped[int] = mapped_column(primary_key=True)
    user_id: Mapped[int] = mapped_column(
        ForeignKey("users.user_id", ondelete="CASCADE"),
        nullable=False,
        index=True,
    )
    token: Mapped[str] = mapped_column(String(512), unique=True, nullable=False)


class PasswordReset(Base):
    __tablename__ = "password_resets"
    email: Mapped[str] = mapped_column(String(255), primary_key=True)
    token_hash: Mapped[str] = mapped_column(String(64), nullable=False)
    expires_at: Mapped[datetime] = mapped_column(DateTime, nullable=False)
