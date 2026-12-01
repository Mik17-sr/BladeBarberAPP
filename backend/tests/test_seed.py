import pytest
from sqlalchemy import create_engine, func, select
from sqlalchemy.orm import sessionmaker
from sqlalchemy.pool import StaticPool

from app.core.security import verify_password
from app.infrastructure.database import Base
from app.infrastructure.models import (
    Administrator,
    Barber,
    BarbershopSettings,
    Client,
    Appointment,
    Commission,
    Expense,
    GameReward,
    InventoryItem,
    LoyaltyCard,
    LoyaltyConfiguration,
    Notification,
    Payment,
    Post,
    Promotion,
    QueueConfiguration,
    Review,
    Schedule,
    Service,
    User,
    WaitlistEntry,
    barber_services,
)
from app.seed import seed, seed_demo_data


@pytest.fixture
def seed_session_factory():
    engine = create_engine(
        "sqlite://",
        connect_args={"check_same_thread": False},
        poolclass=StaticPool,
    )
    Base.metadata.create_all(engine)
    factory = sessionmaker(bind=engine, autoflush=False, expire_on_commit=False)
    yield factory
    engine.dispose()


def test_seed_is_idempotent_and_creates_expected_sample_data(seed_session_factory):
    passwords = {
        "admin": "a-unique-admin-secret",
        "barber": "a-unique-barber-secret",
        "client": "a-unique-client-secret",
    }

    seed(passwords=passwords, session_factory=seed_session_factory)
    seed(passwords=passwords, session_factory=seed_session_factory)

    with seed_session_factory() as db:
        assert db.scalar(select(func.count()).select_from(User)) == 3
        assert db.scalar(select(func.count()).select_from(Service)) == 2
        assert db.scalar(select(func.count()).select_from(BarbershopSettings)) == 1
        assert db.scalar(select(func.count()).select_from(LoyaltyConfiguration)) == 2
        assert db.scalar(select(func.count()).select_from(QueueConfiguration)) == 0
        assert db.scalar(select(func.count()).select_from(barber_services)) == 2

        admin = db.scalar(select(User).where(User.username == "admin"))
        barber = db.scalar(select(User).where(User.username == "barber"))
        client = db.scalar(select(User).where(User.username == "client"))
        assert admin is not None and verify_password(passwords["admin"], admin.password_hash)
        assert barber is not None and verify_password(passwords["barber"], barber.password_hash)
        assert client is not None and verify_password(passwords["client"], client.password_hash)
        assert db.get(Administrator, admin.user_id) is not None
        assert db.get(Barber, barber.user_id) is not None
        assert db.get(Client, client.user_id) is not None


def test_seed_rejects_missing_passwords_before_writing(seed_session_factory):
    with pytest.raises(ValueError, match="BLADEBARBER_INITIAL_CLIENT_PASSWORD"):
        seed(
            passwords={
                "admin": "a-unique-admin-secret",
                "barber": "a-unique-barber-secret",
            },
            session_factory=seed_session_factory,
        )

    with seed_session_factory() as db:
        assert db.scalar(select(func.count()).select_from(User)) == 0
        assert db.scalar(select(func.count()).select_from(Service)) == 0


def test_demo_seed_is_idempotent_and_populates_app_workflows(seed_session_factory):
    passwords = {
        "admin": "a-unique-admin-secret",
        "barber": "a-unique-barber-secret",
        "client": "a-unique-client-secret",
    }

    seed_demo_data(passwords=passwords, session_factory=seed_session_factory)
    seed_demo_data(passwords=passwords, session_factory=seed_session_factory)

    with seed_session_factory() as db:
        assert db.scalar(select(func.count()).select_from(User)) == 3
        assert db.scalar(select(func.count()).select_from(Service)) == 4
        assert db.scalar(select(func.count()).select_from(Schedule)) == 6
        assert db.scalar(select(func.count()).select_from(Appointment)) == 4
        assert db.scalar(select(func.count()).select_from(Payment)) == 2
        assert db.scalar(select(func.count()).select_from(Review)) == 1
        assert db.scalar(select(func.count()).select_from(QueueConfiguration)) == 1
        assert db.scalar(select(func.count()).select_from(WaitlistEntry)) == 1
        assert db.scalar(select(func.count()).select_from(Promotion)) == 1
        assert db.scalar(select(func.count()).select_from(LoyaltyCard)) == 1
        assert db.scalar(select(func.count()).select_from(GameReward)) == 1
        assert db.scalar(select(func.count()).select_from(Notification)) == 3
        assert db.scalar(select(func.count()).select_from(Post)) == 3
        assert db.scalar(select(func.count()).select_from(Commission)) == 2
        assert db.scalar(select(func.count()).select_from(InventoryItem)) == 2
        assert db.scalar(select(func.count()).select_from(Expense)) == 1


@pytest.mark.parametrize(
    ("passwords", "message"),
    [
        (
            {"admin": "a-shared-secret", "barber": "a-shared-secret", "client": "a-client-secret"},
            "different password",
        ),
        (
            {"admin": "short", "barber": "a-barber-secret", "client": "a-client-secret"},
            "12 characters",
        ),
    ],
)
def test_seed_rejects_weak_or_reused_passwords(seed_session_factory, passwords, message):
    with pytest.raises(ValueError, match=message):
        seed(passwords=passwords, session_factory=seed_session_factory)

    with seed_session_factory() as db:
        assert db.scalar(select(func.count()).select_from(User)) == 0
