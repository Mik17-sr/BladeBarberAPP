import smtplib
from datetime import date, time, timedelta
from decimal import Decimal

import pytest
from fastapi.testclient import TestClient
from pydantic import ValidationError

from app.api.routes import shared as shared_routes
from app.infrastructure.database import Base, SessionLocal, engine, normalize_database_url, utc_now
from app.core.config import Settings, settings
from app.core.security import hash_password, hash_token
from app.application import common
from app.infrastructure.media_storage import MediaStorageNotConfigured
from app.infrastructure.models import (
    Administrator,
    Appointment,
    Barber,
    BarberGameRound,
    BarberSlotSpin,
    GameReward,
    LunchBreak,
    Notification,
    PasswordReset,
    Payment,
    QueueConfiguration,
    Schedule,
    Service,
    User,
    WaitlistEntry,
    appointment_services,
    waitlist_entry_services,
)
from app.main import app


def test_postgres_urls_use_psycopg_driver():
    url = "postgresql://postgres.project:secret@pooler.example:5432/postgres?sslmode=require"
    assert normalize_database_url(url) == (
        "postgresql+psycopg://postgres.project:secret@pooler.example:5432/postgres?sslmode=require"
    )
    assert normalize_database_url(url.replace("postgresql://", "postgres://", 1)).startswith(
        "postgresql+psycopg://"
    )


def test_database_url_must_be_configured(monkeypatch):
    monkeypatch.delenv("DATABASE_URL", raising=False)
    with pytest.raises(ValidationError, match="database_url"):
        Settings(_env_file=None)


def test_supabase_transaction_pooler_url_uses_ssl_and_disables_pgbouncer_option():
    url = (
        "postgresql://postgres.project:p%40ssword@pooler.example:6543/postgres"
        "?pgbouncer=true"
    )

    normalized = normalize_database_url(url)

    assert normalized.startswith("postgresql+psycopg://")
    assert "pgbouncer" not in normalized
    assert "sslmode=require" in normalized
    assert "p%40ssword" in normalized


@pytest.fixture
def client():
    Base.metadata.drop_all(bind=engine)
    Base.metadata.create_all(bind=engine)
    with TestClient(app) as test_client:
        yield test_client
    Base.metadata.drop_all(bind=engine)


def register_and_login(client: TestClient) -> str:
    response = client.post("/auth/register", json={
        "name": "Test Client",
        "username": "test_client",
        "email": "client@example.com",
        "phone": "3001234567",
        "password": "password123",
        "password_confirmation": "password123",
    })
    assert response.status_code == 201
    response = client.post("/auth/login", json={"username": "test_client", "password": "password123"})
    assert response.status_code == 200
    return response.json()["access_token"]


def create_barber_and_login(client: TestClient, username: str) -> tuple[int, dict[str, str]]:
    db = SessionLocal()
    try:
        user = User(
            name=username,
            email=f"{username}@example.com",
            username=username,
            password_hash=hash_password("password123"),
            role="barber",
            is_active=True,
        )
        db.add(user)
        db.flush()
        db.add(Barber(barber_id=user.user_id))
        db.commit()
        barber_id = user.user_id
    finally:
        db.close()
    login = client.post("/auth/login", json={"username": username, "password": "password123"})
    assert login.status_code == 200
    return barber_id, {"Authorization": f"Bearer {login.json()['access_token']}"}


def create_admin_and_login(client: TestClient) -> dict[str, str]:
    db = SessionLocal()
    try:
        user = User(
            name="Test Admin",
            email="admin@example.com",
            username="test_admin",
            password_hash=hash_password("password123"),
            role="admin",
            is_active=True,
        )
        db.add(user)
        db.flush()
        db.add(Administrator(administrator_id=user.user_id))
        db.commit()
    finally:
        db.close()
    login = client.post(
        "/auth/login",
        json={"username": "test_admin", "password": "password123"},
    )
    assert login.status_code == 200
    return {"Authorization": f"Bearer {login.json()['access_token']}"}


def test_client_dashboard_includes_active_barbers(client: TestClient):
    token = register_and_login(client)
    barber_id, _ = create_barber_and_login(client, "available_barber")

    response = client.get(
        "/client/dashboard",
        headers={"Authorization": f"Bearer {token}"},
    )

    assert response.status_code == 200
    barbers = response.json()["barbers"]
    assert any(
        barber["barber_id"] == barber_id
        and barber["username"]["name"] == "available_barber"
        for barber in barbers
    )


def test_admin_can_create_barber_with_validated_payload(client: TestClient):
    headers = create_admin_and_login(client)

    response = client.post(
        "/admin/barbers",
        headers=headers,
        json={
            "name": "New Barber",
            "username": "new_barber",
            "email": "NEW.BARBER@example.com",
            "phone": "",
            "password": "password123",
        },
    )

    assert response.status_code == 201
    assert response.json()["barber"]["email"] == "new.barber@example.com"
    assert response.json()["barber"]["role"] == "barber"
    invalid = client.post(
        "/admin/barbers",
        headers=headers,
        json={
            "name": "Bad Barber",
            "username": "bad_barber",
            "email": "not-an-email",
            "password": "password123",
        },
    )
    assert invalid.status_code == 422


def test_post_images_are_uploaded_replaced_and_deleted_in_supabase(client: TestClient, monkeypatch):
    stored_objects = {}

    async def fake_upload(object_path: str, content: bytes, content_type: str):
        stored_objects[object_path] = content

    async def fake_delete(object_path: str):
        stored_objects.pop(object_path, None)

    monkeypatch.setattr(shared_routes, "upload_media", fake_upload)
    monkeypatch.setattr(shared_routes, "delete_media", fake_delete)
    monkeypatch.setattr(
        shared_routes,
        "public_media_url",
        lambda value: f"https://media.example/{value}" if value and value.startswith("posts/") else value,
    )
    token = register_and_login(client)
    headers = {"Authorization": f"Bearer {token}"}

    created = client.post(
        "/posts",
        headers=headers,
        data={"content": "Photo post"},
        files={"image": ("first.jpg", b"first-image", "image/jpeg")},
    )

    assert created.status_code == 201
    post_id = created.json()["post_id"]
    first_url = client.get("/posts", headers=headers).json()[0]["images"][0]
    first_path = first_url.removeprefix("https://media.example/")
    assert first_path in stored_objects
    assert stored_objects[first_path] == b"first-image"

    updated = client.put(
        f"/posts/{post_id}",
        headers=headers,
        data={"content": "Updated photo post"},
        files={"image": ("second.jpg", b"second-image", "image/jpeg")},
    )
    assert updated.status_code == 200
    second_url = client.get("/posts", headers=headers).json()[0]["images"][0]
    second_path = second_url.removeprefix("https://media.example/")
    assert second_path != first_path
    assert first_path not in stored_objects
    assert stored_objects[second_path] == b"second-image"

    deleted = client.delete(f"/posts/{post_id}", headers=headers)
    assert deleted.status_code == 200
    assert second_path not in stored_objects


def test_profile_photo_is_stored_in_supabase_for_authenticated_user(
    client: TestClient,
    monkeypatch,
):
    stored_objects = {}

    async def fake_upload(object_path: str, content: bytes, content_type: str):
        stored_objects[object_path] = content

    async def fake_delete(object_path: str):
        stored_objects.pop(object_path, None)

    public_url = lambda value: (
        f"https://media.example/{value}"
        if value and value.startswith(("posts/", "profiles/"))
        else value
    )
    monkeypatch.setattr(shared_routes, "upload_media", fake_upload)
    monkeypatch.setattr(shared_routes, "delete_media", fake_delete)
    monkeypatch.setattr(shared_routes, "public_media_url", public_url)
    monkeypatch.setattr(common, "public_media_url", public_url)
    headers = {"Authorization": f"Bearer {register_and_login(client)}"}

    first = client.put(
        "/profile/photo",
        headers=headers,
        files={"image": ("avatar.png", b"profile-image", "image/png")},
    )
    assert first.status_code == 200
    first_key = first.json()["photo"].removeprefix("https://media.example/")
    assert first_key.startswith("profiles/")
    assert stored_objects[first_key] == b"profile-image"

    second = client.put(
        "/profile/photo",
        headers=headers,
        files={"image": ("avatar.webp", b"new-profile-image", "image/webp")},
    )
    assert second.status_code == 200
    second_key = second.json()["photo"].removeprefix("https://media.example/")
    assert second_key in stored_objects
    assert first_key not in stored_objects


def test_post_image_upload_requires_server_storage_configuration(
    client: TestClient,
    monkeypatch,
):
    async def reject_upload(*args, **kwargs):
        raise MediaStorageNotConfigured("storage is not configured")

    monkeypatch.setattr(shared_routes, "upload_media", reject_upload)
    headers = {"Authorization": f"Bearer {register_and_login(client)}"}
    response = client.post(
        "/posts",
        headers=headers,
        data={"content": "Photo post"},
        files={"image": ("photo.jpg", b"photo", "image/jpeg")},
    )
    assert response.status_code == 503


def test_posts_only_offer_edit_actions_to_the_owner_or_admin(client: TestClient):
    client_headers = {"Authorization": f"Bearer {register_and_login(client)}"}
    admin_headers = create_admin_and_login(client)

    own_post = client.post(
        "/posts",
        headers=client_headers,
        data={"content": "Client post"},
    )
    admin_post = client.post(
        "/posts",
        headers=admin_headers,
        data={"content": "Admin post"},
    )
    assert own_post.status_code == 201
    assert admin_post.status_code == 201

    client_posts = {
        post["post_id"]: post
        for post in client.get("/posts", headers=client_headers).json()
    }
    assert client_posts[own_post.json()["post_id"]]["can_edit"] is True
    assert client_posts[admin_post.json()["post_id"]]["can_edit"] is False

    admin_posts = client.get("/posts", headers=admin_headers).json()
    assert all(post["can_edit"] is True for post in admin_posts)


def test_routes_are_english_and_complete(client: TestClient):
    schema = client.get("/openapi.json").json()
    actual = {
        (method.upper(), path)
        for path, methods in schema["paths"].items()
        for method in methods
        if method != "parameters" and path != "/health"
    }
    expected = {
        ("GET", "/auth/login"), ("POST", "/auth/login"),
        ("POST", "/auth/register"), ("POST", "/auth/password/forgot"),
        ("GET", "/auth/password/reset/{token}"), ("POST", "/auth/password/reset"),
        ("POST", "/auth/logout"),
        ("GET", "/client/dashboard"), ("GET", "/client/profile"),
        ("PUT", "/client/profile"), ("PUT", "/client/password"),
        ("GET", "/queue/me"), ("GET", "/barbers/{barber_id}/availability"),
        ("POST", "/appointments"),
        ("GET", "/appointments/{appointment_id}/reschedule"),
        ("PUT", "/appointments/{appointment_id}/reschedule"),
        ("GET", "/appointments/available-slots"),
        ("PATCH", "/appointments/{appointment_id}/cancel"),
        ("POST", "/queue/join"), ("DELETE", "/queue/leave"),
        ("GET", "/reviews/appointments/{appointment_id}"),
        ("POST", "/reviews/appointments/{appointment_id}"),
        ("GET", "/barbers/{barber_id}/reviews"),
        ("GET", "/appointments/occupied-slots"), ("GET", "/promotions/active"),
        ("GET", "/games/barber-slice/status"), ("GET", "/game-rewards"),
        ("GET", "/games/barber-slots/status"), ("POST", "/games/barber-slots/spin"),
        ("POST", "/games/barber-slice/rounds"),
        ("POST", "/games/barber-slice/rounds/{round_id}/finish"),
        ("GET", "/loyalty/me"),
        ("GET", "/posts"), ("POST", "/posts"),
        ("DELETE", "/posts/{id}"), ("PUT", "/posts/{id}"),
        ("GET", "/notifications"), ("PATCH", "/notifications/read-all"),
        ("PATCH", "/notifications/{id}/read"),
        ("PUT", "/notifications/device-token"),
        ("DELETE", "/notifications/device-token"),
        ("PUT", "/profile/photo"),
        ("GET", "/admin/profile"), ("PUT", "/admin/profile"), ("PUT", "/admin/password"),
        ("POST", "/admin/barbers"), ("PATCH", "/admin/barbers/{id}/status"),
        ("GET", "/admin/schedules/{barber_id}"), ("PUT", "/admin/schedules"),
        ("PATCH", "/admin/barbershop/status"),
        ("PUT", "/admin/barbershop"), ("POST", "/admin/services"),
        ("DELETE", "/admin/services/{id}"), ("GET", "/admin/dashboard"),
        ("GET", "/admin/availability-notices"),
        ("GET", "/admin/queue/configuration"),
        ("POST", "/admin/queue/configuration"), ("POST", "/admin/queue/deactivate"),
        ("PATCH", "/admin/availability-notices/{id}/respond"),
        ("POST", "/admin/promotions"), ("PUT", "/admin/promotions/{id}"),
        ("PATCH", "/admin/promotions/{id}/status"), ("GET", "/admin/barber-history"),
        ("GET", "/admin/loyalty"), ("PUT", "/admin/loyalty/configuration"),
        ("POST", "/admin/loyalty/{client_id}/redeem"), ("GET", "/admin/reports"),
        ("GET", "/admin/income"), ("GET", "/admin/inventory"),
        ("POST", "/admin/inventory"), ("POST", "/admin/inventory/{id}/stock-in"),
        ("POST", "/admin/inventory/{id}/stock-out"),
        ("POST", "/admin/inventory/{id}/adjust"), ("PUT", "/admin/inventory/{id}"),
        ("DELETE", "/admin/inventory/{id}"),
        ("GET", "/admin/inventory/{id}/movements"),
        ("GET", "/admin/expenses"), ("POST", "/admin/expenses"),
        ("PUT", "/admin/expenses/{id}"), ("DELETE", "/admin/expenses/{id}"),
        ("GET", "/admin/commissions"), ("GET", "/admin/commissions/configuration"),
        ("POST", "/admin/commissions/configuration"),
        ("DELETE", "/admin/commissions/configuration/{id}"),
        ("POST", "/admin/commissions/calculate"),
        ("GET", "/barber/dashboard"), ("PUT", "/barber/profile"),
        ("GET", "/barber/profile"), ("PUT", "/barber/password"),
        ("DELETE", "/barber/posts/{id}"), ("GET", "/barber/shop"),
        ("GET", "/barber/schedule"),
        ("PATCH", "/barber/appointments/{appointment_id}/status"),
        ("DELETE", "/barber/appointments/{appointment_id}"),
        ("GET", "/barber/appointments/to-serve"),
        ("POST", "/barber/appointments/{id}/complete"), ("GET", "/barber/queue"),
        ("POST", "/barber/queue/{id}/start"), ("POST", "/barber/queue/{id}/finish"),
        ("POST", "/barber/queue/{id}/cancel"), ("POST", "/barber/services"),
        ("PATCH", "/barber/appointments/{id}/reschedule"),
        ("GET", "/barber/team"),
        ("POST", "/barber/lunch-blocks"), ("POST", "/barber/availability-notices"),
        ("GET", "/barber/history"),
    }
    assert expected == actual

    register_schema = schema["paths"]["/auth/register"]["post"]["requestBody"]["content"][
        "application/json"
    ]["schema"]
    register_schema_name = register_schema["$ref"].rsplit("/", 1)[-1]
    register_fields = schema["components"]["schemas"][register_schema_name]["properties"]
    assert {"name", "username", "phone", "password_confirmation"} <= register_fields.keys()
    slot_parameters = {
        parameter["name"]
        for parameter in schema["paths"]["/appointments/available-slots"]["get"]["parameters"]
    }
    assert {"appointment_date", "barber_id", "appointment_id"} <= slot_parameters


def test_client_profile_update_and_password_change_revoke_session(client: TestClient):
    token = register_and_login(client)
    headers = {"Authorization": f"Bearer {token}"}

    profile = client.get("/client/profile", headers=headers)
    assert profile.status_code == 200
    assert profile.json()["user"]["username"] == "test_client"

    updated = client.put(
        "/client/profile",
        headers=headers,
        json={
            "name": "Updated Client",
            "username": "updated_client",
            "email": "updated@example.com",
            "phone": "3007654321",
        },
    )
    assert updated.status_code == 200
    assert updated.json()["user"]["name"] == "Updated Client"

    changed = client.put(
        "/client/password",
        headers=headers,
        json={
            "current_password": "password123",
            "password": "new-password123",
            "password_confirmation": "new-password123",
        },
    )
    assert changed.status_code == 200
    assert client.get("/client/profile", headers=headers).status_code == 401
    login = client.post(
        "/auth/login",
        json={"username": "updated_client", "password": "new-password123"},
    )
    assert login.status_code == 200


def test_client_queue_status_is_empty_before_joining(client: TestClient):
    token = register_and_login(client)
    response = client.get(
        "/queue/me",
        headers={"Authorization": f"Bearer {token}"},
    )
    assert response.status_code == 200
    assert response.json() == {
        "active": False,
        "entry": None,
        "queue_active": False,
        "waiting_count": 0,
        "estimated_wait_minutes": 0,
    }


def test_english_routes_accept_english_fields_and_return_english_fields(client: TestClient):
    invalid = client.post("/auth/register", json={
        "name": "English Client",
        "username": "english_client",
        "email": "english@example.com",
        "password": "password123",
        "password_confirmation": "password123",
    })
    assert invalid.status_code == 422
    assert any("phone" in error["loc"] for error in invalid.json()["detail"])

    mixed_fields = client.post("/auth/register", json={
        "name": "English Client",
        "username": "mixed_client",
        "email": "mixed@example.com",
        "phone": "3001234567",
        "password": "password123",
        "password_confirmation": "password123",
        "nombre": "Spanish alias",
    })
    assert mixed_fields.status_code == 422

    registration = client.post("/auth/register", json={
        "name": "English Client",
        "username": "english_client",
        "email": "english@example.com",
        "phone": "3001234567",
        "password": "password123",
        "password_confirmation": "password123",
    })
    assert registration.status_code == 201, registration.text
    user = registration.json()["user"]
    assert user["name"] == "English Client"
    assert user["username"] == "english_client"
    assert user["role"] == "client"
    assert "nombre" not in user

    login = client.post("/auth/login", json={
        "username": "english_client",
        "password": "password123",
    })
    assert login.status_code == 200
    invalid_login = client.post("/auth/login", json={
        "username": "unknown",
        "password": "wrong-password",
    })
    assert invalid_login.status_code == 401
    assert invalid_login.json()["detail"] == "Invalid username or password."
    headers = {"Authorization": f"Bearer {login.json()['access_token']}"}
    dashboard = client.get("/client/dashboard", headers=headers)
    assert dashboard.status_code == 200


def test_register_login_role_protection_and_logout(client: TestClient):
    token = register_and_login(client)
    headers = {"Authorization": f"Bearer {token}"}
    assert client.get("/client/dashboard", headers=headers).status_code == 200
    assert client.get("/admin/dashboard", headers=headers).status_code == 403
    assert client.get("/notifications", headers=headers).json()["unread_count"] == 0
    assert client.post("/auth/logout", headers=headers).status_code == 200
    assert client.get("/client/dashboard", headers=headers).status_code == 401


def test_password_reset_sends_token_and_revokes_existing_sessions(client: TestClient, monkeypatch):
    old_token = register_and_login(client)
    monkeypatch.setattr(settings, "smtp_host", "smtp.example.test")
    monkeypatch.setattr(settings, "smtp_port", 587)
    monkeypatch.setattr(settings, "smtp_username", "smtp-user")
    monkeypatch.setattr(settings, "smtp_password", "smtp-password")
    monkeypatch.setattr(settings, "smtp_from", "no-reply@example.test")
    sent_messages = []

    class SMTPStub:
        def __init__(self, host, port, timeout):
            assert (host, port, timeout) == ("smtp.example.test", 587, 10)

        def __enter__(self):
            return self

        def __exit__(self, exc_type, exc_value, traceback):
            return False

        def starttls(self):
            pass

        def login(self, username, password):
            assert (username, password) == ("smtp-user", "smtp-password")

        def send_message(self, message):
            sent_messages.append(message)

    monkeypatch.setattr("app.api.routes.auth.smtplib.SMTP", SMTPStub)
    unknown = client.post("/auth/password/forgot", json={"email": "unknown@example.com"})
    assert unknown.status_code == 200
    assert not sent_messages
    requested = client.post("/auth/password/forgot", json={"email": "client@example.com"})
    assert requested.status_code == 200, requested.text
    assert requested.json() == unknown.json()
    assert len(sent_messages) == 1
    assert sent_messages[0]["To"] == "client@example.com"
    assert sent_messages[0]["Subject"] == "Restablece tu contraseña | BladeBarber"
    plain_body = sent_messages[0].get_body(preferencelist=("plain",)).get_content()
    html_body = sent_messages[0].get_body(preferencelist=("html",)).get_content()
    assert "POST /auth/password/reset" not in plain_body
    assert "/auth/password/reset" not in html_body
    assert "Restablece tu contraseña" in html_body
    raw_token = plain_body.split("Código de seguridad: ", 1)[1].splitlines()[0]
    assert raw_token in html_body
    assert "vence en 30 minutos" in plain_body
    reset_info = client.get("/auth/password/reset/example-token")
    assert reset_info.status_code == 200
    assert "/auth/password/reset" not in reset_info.json()["message"]

    db = SessionLocal()
    try:
        reset = db.get(PasswordReset, "client@example.com")
        assert reset is not None
        assert reset.token_hash == hash_token(raw_token)
    finally:
        db.close()

    reset_response = client.post("/auth/password/reset", json={
        "email": "client@example.com",
        "token": raw_token,
        "password": "new-password123",
        "password_confirmation": "new-password123",
    })
    assert reset_response.status_code == 200, reset_response.text
    reused = client.post("/auth/password/reset", json={
        "email": "client@example.com",
        "token": raw_token,
        "password": "another-password123",
        "password_confirmation": "another-password123",
    })
    assert reused.status_code == 422
    assert client.get(
        "/client/dashboard",
        headers={"Authorization": f"Bearer {old_token}"},
    ).status_code == 401
    assert client.post(
        "/auth/login",
        json={"username": "test_client", "password": "password123"},
    ).status_code == 401
    assert client.post(
        "/auth/login",
        json={"username": "test_client", "password": "new-password123"},
    ).status_code == 200


def test_failed_password_reset_email_removes_the_unsent_token(client: TestClient, monkeypatch):
    register_and_login(client)
    monkeypatch.setattr(settings, "smtp_host", "smtp.example.test")
    monkeypatch.setattr(settings, "smtp_from", "no-reply@example.test")

    class FailingSMTP:
        def __init__(self, host, port, timeout):
            pass

        def __enter__(self):
            return self

        def __exit__(self, exc_type, exc_value, traceback):
            return False

        def starttls(self):
            pass

        def send_message(self, message):
            raise smtplib.SMTPException("simulated delivery failure")

    monkeypatch.setattr("app.api.routes.auth.smtplib.SMTP", FailingSMTP)
    response = client.post("/auth/password/forgot", json={"email": "client@example.com"})
    assert response.status_code == 502
    db = SessionLocal()
    try:
        assert db.get(PasswordReset, "client@example.com") is None
    finally:
        db.close()


def test_password_reset_requires_smtp_without_exposing_account_existence(
    client: TestClient, monkeypatch
):
    register_and_login(client)
    monkeypatch.setattr(settings, "smtp_host", None)
    monkeypatch.setattr(settings, "smtp_from", None)
    unknown = client.post(
        "/auth/password/forgot",
        json={"email": "unknown@example.com"},
    )
    known = client.post(
        "/auth/password/forgot",
        json={"email": "client@example.com"},
    )
    assert unknown.status_code == known.status_code == 503
    assert unknown.json() == known.json()
    db = SessionLocal()
    try:
        assert db.query(PasswordReset).count() == 0
    finally:
        db.close()


def test_client_can_book_and_cancel_appointment(client: TestClient):
    token = register_and_login(client)
    db = SessionLocal()
    try:
        barber_user = User(
            name="Test Barber", email="barber@example.com", username="test_barber",
            password_hash=hash_password("password123"), role='barber', is_active=True,
        )
        db.add(barber_user)
        db.flush()
        db.add(Barber(barber_id=barber_user.user_id))
        service = Service(name="Haircut", description="Basic haircut", price=20, duration_minutes=30)
        db.add(service)
        db.commit()
        db.refresh(service)
        barber_id, service_id = barber_user.user_id, service.service_id
    finally:
        db.close()
    headers = {"Authorization": f"Bearer {token}"}
    response = client.post("/appointments", headers=headers, json={
        "barber_id": barber_id,
        "appointment_date": (date.today() + timedelta(days=1)).isoformat(),
        "appointment_time": "09:00",
        "services": [service_id],
    })
    assert response.status_code == 201, response.text
    appointment_id = response.json()["appointment"]["appointment_id"]
    barber_login = client.post("/auth/login", json={
        "username": "test_barber",
        "password": "password123",
    })
    barber_headers = {"Authorization": f"Bearer {barber_login.json()['access_token']}"}
    updated = client.patch(
        f"/barber/appointments/{appointment_id}/status",
        headers=barber_headers,
        json={"status": "confirmed"},
    )
    assert updated.status_code == 200, updated.text
    assert updated.json()["appointment"]["status"] == "confirmed"
    reviews = client.get(f"/barbers/{barber_id}/reviews", headers=headers)
    assert reviews.status_code == 200
    ineligible_review = client.get(
        f"/reviews/appointments/{appointment_id}", headers=headers
    )
    assert ineligible_review.status_code == 403
    response = client.patch(f"/appointments/{appointment_id}/cancel", headers=headers)
    assert response.status_code == 200
    assert response.json()["message"] == "Appointment cancelled successfully."


def test_available_slots_respect_schedule_lunch_duration_and_existing_appointments(
    client: TestClient,
):
    token = register_and_login(client)
    appointment_date = date.today() + timedelta(days=7)
    db = SessionLocal()
    try:
        client_user = db.query(User).filter_by(username="test_client").one()
        barber_user = User(
            name="Scheduled Barber",
            email="scheduled_barber@example.com",
            username="scheduled_barber",
            password_hash=hash_password("password123"),
            role="barber",
            is_active=True,
        )
        db.add(barber_user)
        db.flush()
        barber_id = barber_user.user_id
        db.add(Barber(barber_id=barber_id))
        db.add(Schedule(
            barber_id=barber_id,
            weekday=appointment_date.isoweekday(),
            start_time=time(9),
            end_time=time(17),
        ))
        db.add(LunchBreak(
            barber_id=barber_id,
            date=appointment_date,
            start_time=time(12),
            end_time=time(13),
        ))
        service = Service(
            name="Long haircut",
            description="Scheduled haircut",
            price=30,
            duration_minutes=60,
        )
        db.add(service)
        db.flush()
        existing_appointment = Appointment(
            appointment_date=appointment_date,
            appointment_time=time(14),
            status="confirmed",
            client_id=client_user.user_id,
            barber_id=barber_id,
        )
        db.add(existing_appointment)
        db.flush()
        db.execute(appointment_services.insert(), {
            "appointment_id": existing_appointment.appointment_id,
            "service_id": service.service_id,
        })
        db.commit()
    finally:
        db.close()

    response = client.get(
        "/appointments/available-slots",
        params={
            "appointment_date": appointment_date.isoformat(),
            "barber_id": barber_id,
            "duration_minutes": 60,
        },
        headers={"Authorization": f"Bearer {token}"},
    )
    assert response.status_code == 200, response.text
    available = {slot["time"] for slot in response.json()}
    assert "09:00" in available
    assert "13:00" in available
    assert "11:30" not in available
    assert "13:30" not in available
    assert "14:30" not in available
    assert "15:00" in available


def test_queue_positions_and_wait_estimates_update_when_a_client_leaves(client: TestClient):
    first_token = register_and_login(client)
    second_registration = client.post("/auth/register", json={
        "name": "Second Client",
        "username": "second_client",
        "email": "second@example.com",
        "phone": "3001234568",
        "password": "password123",
        "password_confirmation": "password123",
    })
    assert second_registration.status_code == 201
    second_login = client.post(
        "/auth/login",
        json={"username": "second_client", "password": "password123"},
    )
    second_token = second_login.json()["access_token"]

    db = SessionLocal()
    try:
        service = Service(
            name="Quick trim",
            description="Queue test service",
            price=10,
            duration_minutes=15,
        )
        db.add(service)
        db.flush()
        service_id = service.service_id
        db.add(QueueConfiguration(
            start_date=utc_now() - timedelta(minutes=1),
            end_date=utc_now() + timedelta(hours=1),
            active=True,
            service_interval_minutes=20,
        ))
        db.commit()
    finally:
        db.close()

    first_headers = {"Authorization": f"Bearer {first_token}"}
    second_headers = {"Authorization": f"Bearer {second_token}"}
    first_join = client.post(
        "/queue/join",
        headers=first_headers,
        json={"services": [service_id]},
    )
    second_join = client.post(
        "/queue/join",
        headers=second_headers,
        json={"services": [service_id]},
    )
    assert first_join.status_code == second_join.status_code == 201

    second_status = client.get("/queue/me", headers=second_headers).json()
    assert second_status["waiting_count"] == 2
    assert second_status["entry"]["position"] == 2
    assert second_status["estimated_wait_minutes"] == 20

    left = client.delete("/queue/leave", headers=first_headers)
    assert left.status_code == 200
    first_status = client.get("/queue/me", headers=first_headers).json()
    second_status = client.get("/queue/me", headers=second_headers).json()
    assert first_status["active"] is False
    assert second_status["entry"]["position"] == 1
    assert second_status["waiting_count"] == 1
    assert second_status["estimated_wait_minutes"] == 0


def test_barber_slice_uses_a_daily_server_scored_round_and_issues_one_reward(client: TestClient):
    token = register_and_login(client)
    headers = {"Authorization": f"Bearer {token}"}

    started = client.post("/games/barber-slice/rounds", headers=headers)
    assert started.status_code == 201, started.text
    game_round = started.json()
    assert len(game_round["objects"]) == 17
    assert all(item["icon"] in {"✂️", "🪮", "💈", "🪒", "🧴", "🫧"} for item in game_round["objects"])
    game_status = client.get("/games/barber-slice/status", headers=headers)
    assert game_status.status_code == 200
    assert game_status.json()["target_score"] == 8
    assert game_status.json()["reward_amount"] == 2000

    early_finish = client.post(
        f"/games/barber-slice/rounds/{game_round['round_id']}/finish",
        headers=headers,
        json={"hits": []},
    )
    assert early_finish.status_code == 409

    db = SessionLocal()
    try:
        stored_round = db.get(BarberGameRound, game_round["round_id"])
        stored_round.started_at = utc_now() - timedelta(seconds=30)
        db.commit()
    finally:
        db.close()

    targets = [item for item in game_round["objects"] if item["kind"] == "herramienta"][:8]
    result = client.post(
        f"/games/barber-slice/rounds/{game_round['round_id']}/finish",
        headers=headers,
        json={"hits": [
            {
                "object_id": item["object_id"],
                "elapsed_ms": item["spawn_ms"] + item["duration_ms"] // 2,
            }
            for item in targets
        ]},
    )
    assert result.status_code == 200, result.text
    assert result.json()["score"] == 8
    assert result.json()["won"] is True
    reward_id = result.json()["reward"]["reward_id"]
    assert result.json()["reward"]["amount"] == 2000

    repeated = client.post(
        f"/games/barber-slice/rounds/{game_round['round_id']}/finish",
        headers=headers,
        json={"hits": []},
    )
    assert repeated.status_code == 200
    assert repeated.json()["reward"]["reward_id"] == reward_id
    assert client.post("/games/barber-slice/rounds", headers=headers).status_code == 409
    available = client.get("/game-rewards", headers=headers)
    assert available.status_code == 200
    assert [row["reward_id"] for row in available.json()] == [reward_id]


def test_barber_slots_allow_three_daily_spins_and_award_only_the_best_row(
    client: TestClient, monkeypatch: pytest.MonkeyPatch
):
    token = register_and_login(client)
    headers = {"Authorization": f"Bearer {token}"}
    grids = iter([
        [
            ["scissors", "scissors", "scissors", "comb", "razor"],
            ["comb", "comb", "comb", "comb", "comb"],
            ["razor", "razor", "razor", "razor", "soap"],
        ],
        [
            ["scissors", "scissors", "razor", "soap", "brush"],
            ["comb", "razor", "soap", "brush", "mustache"],
            ["razor", "soap", "brush", "mustache", "clippers"],
        ],
        [
            ["scissors", "scissors", "scissors", "scissors", "comb"],
            ["comb", "razor", "soap", "brush", "mustache"],
            ["razor", "soap", "brush", "mustache", "clippers"],
        ],
    ])
    monkeypatch.setattr("app.api.routes.games._new_slot_grid", lambda: next(grids))

    first = client.post("/games/barber-slots/spin", headers=headers)
    assert first.status_code == 201, first.text
    first_spin = first.json()
    assert first_spin["spin_number"] == 1
    assert first_spin["spins_remaining"] == 2
    assert first_spin["reward"]["amount"] == 8000
    assert len(first_spin["rewards"]) == 1

    second = client.post("/games/barber-slots/spin", headers=headers)
    assert second.status_code == 201, second.text
    assert second.json()["spin_number"] == 2
    assert second.json()["reward"] is None

    third = client.post("/games/barber-slots/spin", headers=headers)
    assert third.status_code == 201, third.text
    assert third.json()["spin_number"] == 3
    assert third.json()["spins_remaining"] == 0
    assert third.json()["reward"]["amount"] == 4000

    exhausted = client.post("/games/barber-slots/spin", headers=headers)
    assert exhausted.status_code == 409
    game_status = client.get("/games/barber-slots/status", headers=headers)
    assert game_status.status_code == 200
    assert game_status.json()["spins_used"] == 3
    assert game_status.json()["spins_remaining"] == 0
    assert [spin["spin_number"] for spin in game_status.json()["spins"]] == [1, 2, 3]
    assert len(game_status.json()["rewards"]) == 2

    db = SessionLocal()
    try:
        assert db.query(BarberSlotSpin).count() == 3
    finally:
        db.close()


def test_game_reward_is_reserved_released_on_cancel_and_applied_to_payment(client: TestClient):
    client_token = register_and_login(client)
    client_headers = {"Authorization": f"Bearer {client_token}"}
    client_db = SessionLocal()
    try:
        client_id = client_db.query(User).filter_by(username="test_client").one().user_id
        barber_user = User(
            name="Reward Barber",
            email="reward_barber@example.com",
            username="reward_barber",
            password_hash=hash_password("password123"),
            role="barber",
            is_active=True,
        )
        service = Service(name="Reward haircut", price=5000, duration_minutes=30)
        reward = GameReward(
            client_id=client_id,
            amount=Decimal("2000"),
            expires_at=utc_now() + timedelta(days=7),
        )
        client_db.add_all([barber_user, service, reward])
        client_db.flush()
        client_db.add(Barber(barber_id=barber_user.user_id))
        barber_id, service_id, reward_id = barber_user.user_id, service.service_id, reward.id
        client_db.commit()
    finally:
        client_db.close()

    def book(time_value: str):
        return client.post("/appointments", headers=client_headers, json={
            "barber_id": barber_id,
            "appointment_date": (date.today() + timedelta(days=1)).isoformat(),
            "appointment_time": time_value,
            "services": [service_id],
            "game_reward_id": reward_id,
        })

    appointment_response = book("16:00")
    assert appointment_response.status_code == 201, appointment_response.text
    appointment = appointment_response.json()["appointment"]
    appointment_id = appointment["appointment_id"]
    assert appointment["subtotal"] == 5000
    assert appointment["discount"] == 2000
    assert appointment["total"] == 3000
    assert book("17:00").status_code == 409

    cancelled = client.patch(f"/appointments/{appointment_id}/cancel", headers=client_headers)
    assert cancelled.status_code == 200
    client_db = SessionLocal()
    try:
        assert client_db.get(GameReward, reward_id).appointment_id is None
    finally:
        client_db.close()

    appointment_response = book("17:00")
    assert appointment_response.status_code == 201, appointment_response.text
    appointment_id = appointment_response.json()["appointment"]["appointment_id"]
    barber_login = client.post("/auth/login", json={
        "username": "reward_barber",
        "password": "password123",
    })
    barber_headers = {"Authorization": f"Bearer {barber_login.json()['access_token']}"}
    confirmed = client.patch(
        f"/barber/appointments/{appointment_id}/status",
        headers=barber_headers,
        json={"status": "confirmed"},
    )
    assert confirmed.status_code == 200, confirmed.text
    completed = client.post(
        f"/barber/appointments/{appointment_id}/complete",
        headers=barber_headers,
        json={"payment_method": "Cash"},
    )
    assert completed.status_code == 200, completed.text
    assert completed.json()["subtotal"] == 5000
    assert completed.json()["discount"] == 2000
    assert completed.json()["amount"] == 3000
    client_db = SessionLocal()
    try:
        assert client_db.query(Payment).filter_by(appointment_id=appointment_id).one().amount == 3000
        assert client_db.get(GameReward, reward_id).redeemed_at is not None
    finally:
        client_db.close()


def test_admin_inventory_tracks_stock_movements(client: TestClient):
    db = SessionLocal()
    try:
        admin = User(
            name="Test Admin", email="admin@example.com", username="test_admin",
            password_hash=hash_password("password123"), role="admin", is_active=True,
        )
        db.add(admin)
        db.flush()
        db.add(Administrator(administrator_id=admin.user_id))
        db.commit()
    finally:
        db.close()
    login = client.post("/auth/login", json={"username": "test_admin", "password": "password123"})
    assert login.status_code == 200
    headers = {"Authorization": f"Bearer {login.json()['access_token']}"}
    barber = client.post("/admin/barbers", headers=headers, json={
        "name": "English Barber",
        "username": "english_barber",
        "email": "english.barber@example.com",
        "password": "password123",
        "schedules": {
            "Monday": {"start_time": "09:00", "end_time": "17:00"},
        },
    })
    assert barber.status_code == 201, barber.text
    assert barber.json()["barber"]["name"] == "English Barber"
    db = SessionLocal()
    try:
        schedule = db.query(Schedule).filter_by(barber_id=barber.json()["barber"]["user_id"]).one()
        assert schedule.weekday == 1
        assert schedule.start_time.isoformat() == "09:00:00"
    finally:
        db.close()

    created = client.post("/admin/inventory", headers=headers, json={
        "name": "Hair wax", "unit": "unit",
        "current_quantity": 5, "minimum_quantity": 2,
    })
    assert created.status_code == 201, created.text
    item_id = created.json()["inventory_item"]["id"]
    increased = client.post(f"/admin/inventory/{item_id}/stock-in", headers=headers, json={
        "quantity": 2, "reason": "Restock",
    })
    assert increased.status_code == 200, increased.text
    assert float(increased.json()["inventory_item"]["current_quantity"]) == 7
    history = client.get(f"/admin/inventory/{item_id}/movements", headers=headers)
    assert history.status_code == 200
    assert len(history.json()) == 2

    expense = client.post("/admin/expenses", headers=headers, json={
        "category": "Supplies",
        "description": "Cleaning products",
        "amount": 25,
        "date": date.today().isoformat(),
    })
    assert expense.status_code == 201, expense.text
    assert expense.json()["expense"]["amount"] == 25
    assert "value" not in expense.json()["expense"]


def test_barber_schedule_and_to_serve_include_rescheduled_appointments(client: TestClient):
    client_token = register_and_login(client)
    client_user = SessionLocal()
    try:
        client_id = client_user.query(User).filter_by(username="test_client").one().user_id
    finally:
        client_user.close()
    barber_id, barber_headers = create_barber_and_login(client, "schedule_barber")
    db = SessionLocal()
    try:
        service = Service(name="Cut", price=30, duration_minutes=30)
        db.add(service)
        db.flush()
        appointment_today = Appointment(
            appointment_date=date.today(),
            appointment_time=time(15),
            status="rescheduled",
            client_id=client_id,
            barber_id=barber_id,
        )
        tomorrow = date.today() + timedelta(days=1)
        appointment_tomorrow = Appointment(
            appointment_date=tomorrow,
            appointment_time=time(16),
            status="confirmed",
            client_id=client_id,
            barber_id=barber_id,
        )
        db.add_all([appointment_today, appointment_tomorrow])
        db.flush()
        for appointment in (appointment_today, appointment_tomorrow):
            db.execute(appointment_services.insert().values(
                appointment_id=appointment.appointment_id,
                service_id=service.service_id,
            ))
        db.add(LunchBreak(
            barber_id=barber_id,
            date=tomorrow,
            start_time=time(12),
            end_time=time(13),
            automatic=False,
        ))
        db.add(Schedule(
            barber_id=barber_id,
            weekday=1,
            start_time=time(9),
            end_time=time(17),
        ))
        today_appointment_id = appointment_today.appointment_id
        tomorrow_appointment_id = appointment_tomorrow.appointment_id
        db.commit()
    finally:
        db.close()

    tomorrow = date.today() + timedelta(days=1)
    schedule = client.get(
        "/barber/schedule",
        headers=barber_headers,
        params={"week_start": tomorrow.isoformat(), "selected_date": tomorrow.isoformat()},
    )
    assert schedule.status_code == 200, schedule.text
    assert schedule.json()["date_filter"] == tomorrow.isoformat()
    assert schedule.json()["today_lunch_block"]["date"] == tomorrow.isoformat()
    assert schedule.json()["weekly_schedule"] == [
        {"weekday": 1, "start_time": "09:00", "end_time": "17:00"}
    ]
    assert [row["appointment_id"] for row in schedule.json()["appointments_to_serve"]] == [
        tomorrow_appointment_id
    ]

    to_serve = client.get("/barber/appointments/to-serve", headers=barber_headers)
    assert to_serve.status_code == 200, to_serve.text
    assert [row["appointment_id"] for row in to_serve.json()] == [today_appointment_id]
    assert client.get("/barber/dashboard", headers=barber_headers).status_code == 200
    client_headers = {"Authorization": f"Bearer {client_token}"}
    assert client.get("/barber/dashboard", headers=client_headers).status_code == 403
    assert client.get("/client/dashboard", headers=barber_headers).status_code == 403
    assert client.get("/admin/dashboard", headers=barber_headers).status_code == 403
    assert client.get("/barber/dashboard").status_code == 401


def test_barber_team_returns_active_barbers_and_real_completed_counts(client: TestClient):
    client_token = register_and_login(client)
    barber_id, barber_headers = create_barber_and_login(client, "team_barber")
    colleague_id, _ = create_barber_and_login(client, "team_colleague")
    db = SessionLocal()
    try:
        client_id = db.query(User).filter_by(username="test_client").one().user_id
        barber = db.get(User, barber_id)
        barber.specialty = "Classic cuts"
        db.add_all([
            Appointment(
                appointment_date=date.today(),
                appointment_time=time(10),
                status="completed",
                client_id=client_id,
                barber_id=barber_id,
            ),
            Appointment(
                appointment_date=date.today(),
                appointment_time=time(11),
                status="completed",
                client_id=client_id,
                barber_id=barber_id,
            ),
            Appointment(
                appointment_date=date.today(),
                appointment_time=time(12),
                status="cancelled",
                client_id=client_id,
                barber_id=barber_id,
            ),
        ])
        inactive_user = User(
            name="Inactive Barber",
            email="inactive_barber@example.com",
            username="inactive_barber",
            password_hash=hash_password("password123"),
            role="barber",
            is_active=False,
        )
        db.add(inactive_user)
        db.flush()
        db.add(Barber(barber_id=inactive_user.user_id))
        db.commit()
    finally:
        db.close()

    response = client.get("/barber/team", headers=barber_headers)
    assert response.status_code == 200, response.text
    barbers = response.json()["barbers"]
    assert [row["name"] for row in barbers] == sorted(row["name"] for row in barbers)
    assert {row["user_id"] for row in barbers} == {barber_id, colleague_id}
    own_profile = next(row for row in barbers if row["user_id"] == barber_id)
    assert own_profile["specialty"] == "Classic cuts"
    assert own_profile["completed_appointments"] == 2
    assert len(barbers) == 2
    assert client.get(
        "/barber/team",
        headers={"Authorization": f"Bearer {client_token}"},
    ).status_code == 403
    assert client.get("/barber/team").status_code == 401


def test_barber_history_reports_completed_appointment_statistics(client: TestClient):
    register_and_login(client)
    barber_id, barber_headers = create_barber_and_login(client, "history_barber")
    db = SessionLocal()
    try:
        client_id = db.query(User).filter_by(username="test_client").one().user_id
        service = Service(name="History haircut", price=Decimal("18000"), duration_minutes=30)
        db.add(service)
        db.flush()
        appointment = Appointment(
            appointment_date=date.today(),
            appointment_time=time(10),
            status="completed",
            client_id=client_id,
            barber_id=barber_id,
        )
        db.add(appointment)
        db.flush()
        db.execute(appointment_services.insert().values(
            appointment_id=appointment.appointment_id,
            service_id=service.service_id,
        ))
        db.add(Appointment(
            appointment_date=date.today(),
            appointment_time=time(11),
            status="cancelled",
            client_id=client_id,
            barber_id=barber_id,
        ))
        db.commit()
    finally:
        db.close()

    response = client.get("/barber/history", headers=barber_headers)

    assert response.status_code == 200, response.text
    assert response.json()["stats"] == {
        "appointment_count": 1,
        "total_revenue": 18000.0,
        "service_count": 1,
    }


def test_barber_can_complete_only_confirmed_appointments_once(client: TestClient):
    register_and_login(client)
    client_db = SessionLocal()
    try:
        client_id = client_db.query(User).filter_by(username="test_client").one().user_id
    finally:
        client_db.close()
    barber_id, barber_headers = create_barber_and_login(client, "completion_barber")
    db = SessionLocal()
    try:
        service = Service(name="Shave", price=25, duration_minutes=20)
        db.add(service)
        db.flush()
        appointment = Appointment(
            appointment_date=date.today(),
            appointment_time=time(16),
            status="pending",
            client_id=client_id,
            barber_id=barber_id,
        )
        db.add(appointment)
        db.flush()
        db.execute(appointment_services.insert().values(
            appointment_id=appointment.appointment_id,
            service_id=service.service_id,
        ))
        appointment_id = appointment.appointment_id
        db.commit()
    finally:
        db.close()

    path = f"/barber/appointments/{appointment_id}/complete"
    rejected = client.post(path, headers=barber_headers, json={"payment_method": "Cash"})
    assert rejected.status_code == 409
    updated = client.patch(
        f"/barber/appointments/{appointment_id}/status",
        headers=barber_headers,
        json={"status": "confirmed"},
    )
    assert updated.status_code == 200, updated.text
    completed = client.post(path, headers=barber_headers, json={"payment_method": "Cash"})
    assert completed.status_code == 200, completed.text
    assert completed.json()["amount"] == 25
    repeated = client.post(path, headers=barber_headers, json={"payment_method": "Cash"})
    assert repeated.status_code == 200
    assert repeated.json()["message"] == "This appointment has already been completed."

    db = SessionLocal()
    try:
        assert db.query(Payment).filter_by(appointment_id=appointment_id).count() == 1
        assert db.get(Appointment, appointment_id).status == "completed"
    finally:
        db.close()


def test_barber_queue_processing_is_scoped_to_the_assigned_barber(client: TestClient):
    register_and_login(client)
    db = SessionLocal()
    try:
        client_id = db.query(User).filter_by(username="test_client").one().user_id
        service = Service(name="Beard trim", price=18, duration_minutes=15)
        db.add(service)
        db.flush()
        turn = WaitlistEntry(client_id=client_id, position=1, status="waiting")
        db.add(turn)
        db.flush()
        db.execute(waitlist_entry_services.insert().values(
            queue_entry_id=turn.queue_entry_id,
            service_id=service.service_id,
        ))
        turn_id = turn.queue_entry_id
        db.commit()
    finally:
        db.close()
    barber_id, barber_headers = create_barber_and_login(client, "queue_barber")
    other_barber_id, other_barber_headers = create_barber_and_login(client, "other_queue_barber")

    started = client.post(f"/barber/queue/{turn_id}/start", headers=barber_headers)
    assert started.status_code == 200, started.text
    assert started.json()["appointment"]["barber_id"] == barber_id
    assert client.post(
        f"/barber/queue/{turn_id}/finish",
        headers=other_barber_headers,
        json={"payment_method": "Cash"},
    ).status_code == 404
    finished = client.post(
        f"/barber/queue/{turn_id}/finish",
        headers=barber_headers,
        json={"payment_method": "Cash"},
    )
    assert finished.status_code == 200, finished.text
    assert finished.json()["amount"] == 18
    assert client.post(
        f"/barber/queue/{turn_id}/finish",
        headers=barber_headers,
        json={"payment_method": "Cash"},
    ).status_code == 409

    db = SessionLocal()
    try:
        turn = db.get(WaitlistEntry, turn_id)
        assert turn.status == "completed"
        assert db.query(Payment).filter_by(appointment_id=turn.appointment_id).count() == 1
        cancelled_turn = WaitlistEntry(client_id=turn.client_id, position=1, status="waiting")
        assigned_elsewhere = WaitlistEntry(
            client_id=turn.client_id,
            barber_id=other_barber_id,
            position=2,
            status="assigned",
        )
        db.add_all([cancelled_turn, assigned_elsewhere])
        db.flush()
        for entry in (cancelled_turn, assigned_elsewhere):
            db.execute(waitlist_entry_services.insert().values(
                queue_entry_id=entry.queue_entry_id,
                service_id=service.service_id,
            ))
        cancelled_turn_id = cancelled_turn.queue_entry_id
        assigned_elsewhere_id = assigned_elsewhere.queue_entry_id
        db.commit()
    finally:
        db.close()

    assert client.post(
        f"/barber/queue/{assigned_elsewhere_id}/start", headers=barber_headers
    ).status_code == 404
    assert client.post(
        f"/barber/queue/{assigned_elsewhere_id}/cancel", headers=barber_headers
    ).status_code == 404
    started_for_cancellation = client.post(
        f"/barber/queue/{cancelled_turn_id}/start", headers=barber_headers
    )
    assert started_for_cancellation.status_code == 200, started_for_cancellation.text
    assert client.post(
        f"/barber/queue/{cancelled_turn_id}/cancel", headers=other_barber_headers
    ).status_code == 404
    cancelled = client.post(
        f"/barber/queue/{cancelled_turn_id}/cancel", headers=barber_headers
    )
    assert cancelled.status_code == 200, cancelled.text
    db = SessionLocal()
    try:
        cancelled_turn = db.get(WaitlistEntry, cancelled_turn_id)
        assert cancelled_turn.status == "no_show"
        assert db.get(Appointment, cancelled_turn.appointment_id).status == "cancelled"
        assert db.query(Notification).filter_by(
            user_id=cancelled_turn.client_id, type="appointment_cancelled"
        ).count() == 1
    finally:
        db.close()


def test_notifications_are_private_and_read_operations_are_persisted(client: TestClient):
    first_token = register_and_login(client)
    second_register = client.post("/auth/register", json={
        "name": "Second Client",
        "username": "second_client",
        "email": "second@example.com",
        "phone": "3001234568",
        "password": "password123",
        "password_confirmation": "password123",
    })
    assert second_register.status_code == 201
    second_login = client.post(
        "/auth/login", json={"username": "second_client", "password": "password123"}
    )
    assert second_login.status_code == 200
    second_headers = {"Authorization": f"Bearer {second_login.json()['access_token']}"}
    db = SessionLocal()
    try:
        first_id = db.query(User).filter_by(username="test_client").one().user_id
        second_id = db.query(User).filter_by(username="second_client").one().user_id
        first_note = Notification(user_id=first_id, type="general", message="First", read=False)
        second_note = Notification(user_id=second_id, type="general", message="Second", read=False)
        db.add_all([first_note, second_note])
        db.commit()
        first_note_id, second_note_id = first_note.id, second_note.id
    finally:
        db.close()

    first_headers = {"Authorization": f"Bearer {first_token}"}
    first_list = client.get("/notifications", headers=first_headers)
    assert first_list.status_code == 200
    assert first_list.json()["unread_count"] == 1
    assert [row["id"] for row in first_list.json()["notifications"]] == [first_note_id]
    assert client.patch(f"/notifications/{second_note_id}/read", headers=first_headers).status_code == 404
    assert client.patch(f"/notifications/{first_note_id}/read", headers=first_headers).status_code == 200
    assert client.patch("/notifications/read-all", headers=second_headers).status_code == 200
    assert client.get("/notifications", headers=second_headers).json()["unread_count"] == 0


def test_device_token_registration_requires_auth_and_is_idempotent(client: TestClient):
    token = register_and_login(client)
    headers = {"Authorization": f"Bearer {token}"}
    request = {"token": "firebase-device-token-value-123456"}

    assert client.put("/notifications/device-token", json=request).status_code == 401
    first = client.put("/notifications/device-token", headers=headers, json=request)
    second = client.put("/notifications/device-token", headers=headers, json=request)

    assert first.status_code == second.status_code == 200
    assert first.json()["message"] == "Device registered for phone notifications."
    from app.infrastructure.models import DeviceToken

    with SessionLocal() as db:
        rows = db.query(DeviceToken).filter_by(token=request["token"]).all()
        assert len(rows) == 1


def test_device_token_can_only_be_unregistered_by_its_owner(client: TestClient):
    first_token = register_and_login(client)
    first_headers = {"Authorization": f"Bearer {first_token}"}
    request = {"token": "firebase-device-token-value-654321"}
    assert client.put(
        "/notifications/device-token", headers=first_headers, json=request
    ).status_code == 200

    registered = client.post("/auth/register", json={
        "name": "Second Client",
        "username": "second_device_owner",
        "email": "second@example.com",
        "phone": "3001234568",
        "password": "password123",
        "password_confirmation": "password123",
    })
    assert registered.status_code == 201
    second_token = client.post(
        "/auth/login",
        json={"username": "second_device_owner", "password": "password123"},
    ).json()["access_token"]
    second_headers = {"Authorization": f"Bearer {second_token}"}
    assert client.request(
        "DELETE",
        "/notifications/device-token",
        headers=second_headers,
        json=request,
    ).status_code == 200

    from app.infrastructure.models import DeviceToken

    with SessionLocal() as db:
        assert db.query(DeviceToken).filter_by(token=request["token"]).count() == 1
    assert client.request(
        "DELETE",
        "/notifications/device-token",
        headers=first_headers,
        json=request,
    ).status_code == 200
    with SessionLocal() as db:
        assert db.query(DeviceToken).filter_by(token=request["token"]).count() == 0


def test_advance_cancellation_notice_cancels_and_notifies_affected_client(client: TestClient):
    register_and_login(client)
    db = SessionLocal()
    try:
        client_id = db.query(User).filter_by(username="test_client").one().user_id
    finally:
        db.close()
    barber_id, barber_headers = create_barber_and_login(client, "notice_barber")
    db = SessionLocal()
    try:
        appointment = Appointment(
            appointment_date=date.today() + timedelta(days=1),
            appointment_time=time(14),
            status="confirmed",
            client_id=client_id,
            barber_id=barber_id,
        )
        db.add(appointment)
        db.commit()
        appointment_id = appointment.appointment_id
    finally:
        db.close()

    response = client.post("/barber/availability-notices", headers=barber_headers, json={
        "date": (date.today() + timedelta(days=1)).isoformat(),
        "type": "advance_cancellation",
        "reason": "Personal schedule change",
        "affected_time": "14:00",
    })
    assert response.status_code == 201, response.text
    db = SessionLocal()
    try:
        assert db.get(Appointment, appointment_id).status == "cancelled"
        notification = db.query(Notification).filter_by(user_id=client_id).one()
        assert notification.type == "appointment_cancelled"
    finally:
        db.close()
