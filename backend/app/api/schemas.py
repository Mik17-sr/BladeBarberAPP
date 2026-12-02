from datetime import date, datetime, time
from decimal import Decimal

from pydantic import BaseModel, ConfigDict, EmailStr, Field, model_validator

class APIModel(BaseModel):
    model_config = ConfigDict(from_attributes=True)


class InputModel(BaseModel):
    model_config = ConfigDict(extra="forbid")


class LoginInput(InputModel):
    username: str = Field(min_length=1, max_length=50)
    password: str = Field(min_length=1)


class RegisterInput(InputModel):
    name: str = Field(min_length=1, max_length=120)
    username: str = Field(min_length=1, max_length=50)
    email: EmailStr
    phone: str = Field(min_length=7, max_length=30)
    password: str = Field(min_length=6, max_length=128)
    password_confirmation: str = Field(min_length=6, max_length=128)

    @model_validator(mode="after")
    def check_confirmation(self):
        if self.password != self.password_confirmation:
            raise ValueError('Passwords do not match.')
        return self


class BarberCreateInput(InputModel):
    name: str = Field(min_length=1, max_length=120)
    username: str = Field(min_length=1, max_length=50)
    email: EmailStr
    phone: str | None = Field(default=None, max_length=30)
    password: str = Field(min_length=8, max_length=128)
    schedules: dict[str, dict[str, str]] = Field(default_factory=dict)


class PasswordResetInput(InputModel):
    email: EmailStr
    token: str = Field(min_length=10)
    password: str = Field(min_length=6, max_length=128)
    password_confirmation: str = Field(min_length=6, max_length=128)

    @model_validator(mode="after")
    def check_confirmation(self):
        if self.password != self.password_confirmation:
            raise ValueError('Passwords do not match.')
        return self


class DeviceTokenInput(InputModel):
    token: str = Field(min_length=20, max_length=512)


class UserOut(APIModel):
    user_id: int
    name: str
    username: str
    email: EmailStr
    phone: str | None
    role: str
    photo: str | None = None


class ServiceInput(InputModel):
    name: str = Field(min_length=1, max_length=100)
    description: str | None = None
    price: Decimal = Field(ge=0)
    duration_minutes: int = Field(ge=1)


class AppointmentInput(InputModel):
    barber_id: int = Field(gt=0)
    appointment_date: date
    appointment_time: time
    services: list[int] = Field(min_length=1)
    game_reward_id: int | None = Field(default=None, gt=0)


class BarberGameHitInput(InputModel):
    object_id: str = Field(min_length=1, max_length=64)
    elapsed_ms: int = Field(ge=0, le=18000)


class BarberGameFinishInput(InputModel):
    hits: list[BarberGameHitInput] = Field(max_length=17)


class RescheduleInput(InputModel):
    appointment_date: date
    appointment_time: time
    barber_id: int = Field(gt=0)


class AppointmentStatusInput(InputModel):
    status: str = Field(pattern="^(pending|confirmed|cancelled)$")


class ReviewInput(InputModel):
    appointment_rating: int = Field(ge=1, le=5)
    service_rating: int = Field(ge=1, le=5)
    result_rating: int = Field(ge=1, le=5)
    notes: str | None = Field(default=None, max_length=1000)


class QueueInput(InputModel):
    services: list[int] = Field(min_length=1)


class PostInput(InputModel):
    content: str = Field(min_length=1)


class PostUpdateInput(InputModel):
    content: str = Field(min_length=1)


class PromotionInput(InputModel):
    name: str = Field(min_length=1, max_length=120)
    description: str
    terms: str | None = None
    start_date: date
    expiration_date: date

    @model_validator(mode="after")
    def check_dates(self):
        if self.expiration_date < self.start_date:
            raise ValueError('The expiration date cannot be earlier than the start date.')
        return self


class InventoryInput(InputModel):
    name: str = Field(min_length=1, max_length=120)
    unit: str = Field(min_length=1, max_length=40)
    current_quantity: Decimal = Field(ge=0)
    minimum_quantity: Decimal = Field(ge=0)
    description: str | None = Field(default=None, max_length=300)


class InventoryUpdateInput(InputModel):
    name: str = Field(min_length=1, max_length=120)
    unit: str = Field(min_length=1, max_length=40)
    minimum_quantity: Decimal = Field(ge=0)
    description: str | None = Field(default=None, max_length=300)


class InventoryQuantityInput(InputModel):
    quantity: Decimal = Field(gt=0)
    reason: str | None = Field(default=None, max_length=200)


class InventoryAdjustmentInput(InputModel):
    new_quantity: Decimal = Field(ge=0)
    reason: str | None = Field(default=None, max_length=200)


class ExpenseInput(InputModel):
    category: str = Field(min_length=1, max_length=80)
    description: str = Field(min_length=1, max_length=300)
    amount: Decimal = Field(gt=0)
    date: date
    supplier: str | None = Field(default=None, max_length=150)


class AvailabilityNoticeDecisionInput(InputModel):
    decision: str = Field(pattern="^(approved|rejected)$")


class QueueConfigurationInput(InputModel):
    start_date: datetime
    end_date: datetime
    service_interval_minutes: int = Field(ge=5, le=120)

    @model_validator(mode="after")
    def check_dates(self):
        if self.end_date <= self.start_date:
            raise ValueError('The end date must be after the start date.')
        return self


class LoyaltyConfigurationInput(InputModel):
    visit_threshold: int = Field(ge=1, le=100)
    benefit_description: str = Field(min_length=1, max_length=200)


class CommissionConfigurationInput(InputModel):
    percentage: Decimal = Field(ge=0, le=100)
    effective_from: date
    effective_until: date | None = None
    service_id: int | None = None


class ProfileInput(InputModel):
    name: str = Field(min_length=1, max_length=100)
    email: EmailStr
    username: str = Field(min_length=1, max_length=50)
    phone: str | None = Field(default=None, max_length=30)


class PasswordChangeInput(InputModel):
    current_password: str
    password: str = Field(min_length=8, max_length=128)
    password_confirmation: str = Field(min_length=8, max_length=128)

    @model_validator(mode="after")
    def check_confirmation(self):
        if self.password != self.password_confirmation:
            raise ValueError('Passwords do not match.')
        return self
