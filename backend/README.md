# BladeBarber API

FastAPI JSON API for the operations exposed by the Laravel application's `routes/web.php`. Routes, request fields, response fields, messages, and the physical database schema use English names. Spanish aliases are not accepted. The Laravel application is not modified.

The API uses Supabase PostgreSQL via `DATABASE_URL`; schema changes are managed with Alembic. Set `DATABASE_URL` explicitly before starting the API. SQLite remains available for local-only development by setting `DATABASE_URL=sqlite:///./bladebarber.db`; there is no implicit SQLite fallback, to avoid silently writing to an empty local database when the Supabase configuration is missing.

```text
# Supabase Session Pooler for an IPv4-only persistent backend.
DATABASE_URL=postgresql://postgres.<project-ref>:<percent-encoded-password>@<pooler-host>:5432/postgres

# Alembic migration URL; use the same Session Pooler URI when Direct IPv6 is unavailable.
DIRECT_URL=postgresql://postgres.<project-ref>:<percent-encoded-password>@<pooler-host>:5432/postgres
```

The backend uses Psycopg 3 and requires TLS for PostgreSQL connections. In this configuration both URLs use the Shared Session Pooler, which is IPv4-compatible and supports this persistent API and Alembic migrations. `DIRECT_URL` is the application's Alembic override name; it does not require Supabase's IPv6-only Direct endpoint. Copy the pooler host and username exactly from the Supabase dashboard; do not infer them from the project region. URL-encode special characters in the database password. Keep both URLs in `backend/.env`; never put database credentials in Android or source control. For serverless deployments, the Transaction Pooler uses port 6543 and requires prepared statements to be disabled. MySQL remains an optional driver (`pip install -e ".[mysql]"`).

Post images and profile photos are uploaded to the public Supabase Storage bucket configured by `SUPABASE_MEDIA_BUCKET` (default `bladebarber-media`). Create that bucket in the Supabase project and configure `SUPABASE_URL` plus the server-only `SUPABASE_SERVICE_ROLE_KEY` in `backend/.env`. The service-role key must never be included in the Android app or committed to source control. New uploads store object keys in the database and return public URLs; existing `/publicaciones/...` image paths remain readable during migration.

Phone push notifications use Firebase Cloud Messaging. Put the Android app's `google-services.json` in `app/google-services.json`. On the backend, keep a Firebase Admin service-account JSON outside the repository and set `FIREBASE_SERVICE_ACCOUNT_FILE` to its absolute path in `backend/.env`. The API stores per-user FCM device tokens; never copy the Firebase Admin service-account key into the Android app or source control. If Firebase Admin is not configured, in-app notifications are still saved, while the API logs that phone delivery is unavailable.

`alembic upgrade head` creates the API schema in Supabase and applies the English-schema migration. The existing local SQLite database is not copied automatically; use a deliberate data-import process if existing records are required. Keep historical migration revisions unchanged.

## Local setup

```powershell
py -m venv .venv
.\.venv\Scripts\Activate.ps1
Copy-Item .env.example .env
pip install -e ".[test]"
alembic upgrade head
uvicorn app.main:app --reload
```

Before upgrading the schema, replace both Supabase URL placeholders in `backend/.env` with the project's exact Session Pooler URI. The server reads this file from the backend directory regardless of the shell's working directory. To use SQLite locally instead, set `DATABASE_URL=sqlite:///./bladebarber.db` and remove or leave `DIRECT_URL` unset. Alembic prefers `DIRECT_URL`; when overriding URLs in PowerShell, point both variables at the local database:

```powershell
$env:DATABASE_URL = "sqlite:///./bladebarber.db"
$env:DIRECT_URL = $env:DATABASE_URL
```

If `DATABASE_URL` is missing, application startup fails with a configuration error rather than falling back to SQLite.

Interactive API documentation: `http://127.0.0.1:8000/docs`. Health check: `GET /health`.

## Optional sample data

To create generic admin, barber, and client accounts plus demo services, schedules, appointments, an active queue, and related workflow data, set three different passwords of at least 12 characters in `backend/.env`:

```text
BLADEBARBER_INITIAL_ADMIN_PASSWORD=
BLADEBARBER_INITIAL_BARBER_PASSWORD=
BLADEBARBER_INITIAL_CLIENT_PASSWORD=
```

Then run `python -m app.seed` from the `backend` directory. The demo seed is repeatable and does not overwrite existing account passwords. Use a local SQLite database when exercising these workflows. Passwords are never printed; do not commit `.env`.

For production, set a unique `JWT_SECRET_KEY` of at least 32 characters, `APP_ENV=production`, `DATABASE_URL`, and allowed origins in `CORS_ORIGINS`. Password recovery requires `SMTP_HOST` and `SMTP_FROM`; `SMTP_PORT` defaults to 587, while `SMTP_USERNAME` and `SMTP_PASSWORD` are optional but must be provided together to authenticate. Delivery uses STARTTLS. Keep provider credentials in `backend/.env`, never in Android or source control. With incomplete SMTP configuration, every syntactically valid recovery request returns `503`, regardless of whether the address exists.

## Android authentication

Register with `POST /auth/register`:

```json
{
  "name": "Example Client",
  "username": "example_client",
  "email": "client@example.com",
  "phone": "3001234567",
  "password": "a-strong-password",
  "password_confirmation": "a-strong-password"
}
```

Sign in with `POST /auth/login` using `username` and `password`. The response contains `access_token`, `token_type`, `expires_at`, and the public user profile. Send the token on protected routes:

```http
Authorization: Bearer <access_token>
```

Tokens are signed with JWT HS256, expire according to `ACCESS_TOKEN_MINUTES`, and can be revoked using `POST /auth/logout`. The `client`, `barber`, and `admin` roles protect their respective operations. Passwords are stored with PBKDF2-HMAC-SHA256.

Password recovery uses `POST /auth/password/forgot` with `{"email":"client@example.com"}`. For an active registered address, the API emails a one-time token valid for 30 minutes. Unknown addresses receive the same generic response, without sending mail. Submit the email, token, new `password`, and `password_confirmation` to `POST /auth/password/reset`; a successful reset invalidates existing sessions. SMTP delivery failures return `502` and do not leave a usable reset token in the database. `GET /auth/password/reset/{token}` is informational; the reset is performed by the POST endpoint.

## English route groups

| Area | Methods and routes |
|---|---|
| Authentication | `GET, POST /auth/login`; `POST /auth/register`; `POST /auth/password/forgot`; `GET /auth/password/reset/{token}`; `POST /auth/password/reset`; `POST /auth/logout` |
| Client | `GET /client/dashboard`; `GET /barbers/{barber_id}/availability`; `POST /appointments`; `GET, PUT /appointments/{appointment_id}/reschedule`; `GET /appointments/available-slots`; `PATCH /appointments/{appointment_id}/cancel`; `GET /appointments/occupied-slots` |
| Queue, reviews, offers, loyalty | `POST /queue/join`; `DELETE /queue/leave`; `GET, POST /reviews/appointments/{appointment_id}`; `GET /barbers/{barber_id}/reviews`; `GET /promotions/active`; `GET /loyalty/me` |
| Games and rewards | `GET /games/barber-slice/status`; `POST /games/barber-slice/rounds`; `POST /games/barber-slice/rounds/{round_id}/finish`; `GET /games/barber-slots/status`; `POST /games/barber-slots/spin`; `GET /game-rewards` |
| Posts and notifications | `POST /posts`; `PUT, DELETE /posts/{id}`; `PUT /profile/photo`; `GET /notifications`; `PUT /notifications/device-token`; `PATCH /notifications/read-all`; `PATCH /notifications/{id}/read` |
| Administration | `GET /admin/dashboard`; `PUT /admin/profile`, `/admin/password`, `/admin/schedules`, `/admin/barbershop`, `/admin/loyalty/configuration`; `POST /admin/barbers`, `/admin/services`, `/admin/queue/configuration`, `/admin/promotions`, `/admin/loyalty/{client_id}/redeem`, `/admin/inventory`, `/admin/inventory/{id}/stock-in`, `/admin/inventory/{id}/stock-out`, `/admin/inventory/{id}/adjust`, `/admin/expenses`, `/admin/commissions/configuration`, `/admin/commissions/calculate`; `PATCH /admin/barbers/{id}/status`, `/admin/barbershop/status`, `/admin/availability-notices/{id}/respond`, `/admin/promotions/{id}/status`; `POST /admin/queue/deactivate`; `GET /admin/barber-history`, `/admin/loyalty`, `/admin/reports`, `/admin/income`, `/admin/inventory`, `/admin/inventory/{id}/movements`, `/admin/expenses`, `/admin/commissions`; `PUT /admin/promotions/{id}`, `/admin/inventory/{id}`, `/admin/expenses/{id}`; `DELETE /admin/services/{id}`, `/admin/inventory/{id}`, `/admin/expenses/{id}`, `/admin/commissions/configuration/{id}` |
| Barber | `GET /barber/dashboard`, `/barber/schedule`, `/barber/team`, `/barber/appointments/to-serve`, `/barber/queue`, `/barber/history`; `PUT /barber/profile`, `/barber/password`; `DELETE /barber/posts/{id}`, `/barber/appointments/{appointment_id}`; `PATCH /barber/appointments/{appointment_id}/status`, `/barber/appointments/{id}/reschedule`; `POST /barber/appointments/{id}/complete`, `/barber/queue/{id}/start`, `/barber/queue/{id}/finish`, `/barber/queue/{id}/cancel`, `/barber/services`, `/barber/lunch-blocks`, `/barber/availability-notices` |

`/docs` and `/openapi.json` expose the complete machine-readable schema. Spanish route paths are not registered.

## Contract for Android

All paths below are relative to the API base URL. Send JSON unless the endpoint says otherwise. Authenticated requests use `Authorization: Bearer <access_token>`. A client token is accepted by client routes, a barber token by barber routes, and an admin token by admin routes. Shared post and notification routes accept any authenticated role. Accessing another role's protected route returns `403`; missing/invalid authentication returns `401`.

### Barber

| Method and path | Request | Successful response |
|---|---|---|
| `GET /barber/dashboard` | None | `appointments_by_week`, `appointments_today`, `appointments_to_serve`, `appointments_today_count`, `availability_notices`, `services` |
| `GET /barber/schedule` | Optional ISO dates `week_start`, `selected_date` | `appointments_by_week`, `appointments_for_day`, `appointments_today`, `appointments_to_serve`, `weekly_schedule` (weekday 1=Monday through 7=Sunday, with `start_time`/`end_time`), `week_start`, `week_end`, `date_filter`, `appointments_today_count`, `today_lunch_block`, `availability_notices`, `services` |
| `GET /barber/team` | None | `barbers` array of active barbers with `user_id`, `name`, `specialty`, `photo`, and the actual `completed_appointments` count |
| `PUT /barber/profile` | `name`, `email`, optional `phone`, `specialty`, `bio` | `message`, `user` |
| `PUT /barber/password` | `current_password`, `password`, `password_confirmation` | `message`; the current bearer token is revoked |
| `PATCH /barber/appointments/{appointment_id}/status` | `{"status":"pending\|confirmed\|cancelled"}` | `message`, `appointment` |
| `DELETE /barber/appointments/{appointment_id}` | None | `message` |
| `GET /barber/appointments/to-serve` | None | Appointment array for today in `confirmed` or `rescheduled` state |
| `POST /barber/appointments/{id}/complete` | Optional `payment_method` (defaults to `Cash`), optional `redeem_benefit` boolean | `message`, `amount`; only confirmed/rescheduled appointments can be completed |
| `PATCH /barber/appointments/{id}/reschedule` | `new_time` (ISO datetime), `reschedule_reason` | `message`, `appointment` |
| `GET /barber/queue` | None | `queue`, `queue_entries`, `queue_count`, `queue_active` |
| `POST /barber/queue/{id}/start` | None | `message`, `appointment`; the turn is assigned to the authenticated barber |
| `POST /barber/queue/{id}/finish` | Required `payment_method` | `message`, `amount`; only the assigned barber can finish an in-service turn |
| `POST /barber/queue/{id}/cancel` | None | `message`; only the assigned barber can cancel an assigned/in-service turn; any barber can cancel an unassigned waiting turn |
| `POST /barber/services` | `name`, optional `description`, `price`, `duration_minutes` | `message`, `service` |
| `POST /barber/lunch-blocks` | `date`, `start_time` (`12:00` or `13:00`) | `message`, `lunch_break` |
| `POST /barber/availability-notices` | `date`, `type` (`no_show`, `advance_cancellation`, `other`), `reason`; optional `affected_time` | `message`, `availability_notice`; advance-cancellation notices cancel matching pending/confirmed appointments and notify affected clients |
| `GET /barber/history` | Optional ISO `start_date`, `end_date`, `page` (1-based; 15 per page) | `data`, `page`, `per_page`, `total`, `stats` |
| `DELETE /barber/posts/{id}` | None | `message`; only the post owner can delete it |

Appointment objects include `appointment_id`, `appointment_date`, `appointment_time`, `status`, `client_id`, `client`, `barber_id`, `barber`, `services`, `subtotal`, `discount`, `total`, and `duration_minutes`. `POST /appointments` accepts an optional `game_reward_id`.

### Barber Slice game and rewards

| Method and path | Request | Successful response |
|---|---|---|
| `GET /games/barber-slice/status` | None | `played_today`, `round_state`, `score`, `won`, `target_score`, `reward_amount`, `active_round`, and available `rewards` |
| `POST /games/barber-slice/rounds` | None | A server-generated daily round with `round_id`, `duration_ms`, `target_score`, `elapsed_ms`, and barber-tool/foam `objects` |
| `POST /games/barber-slice/rounds/{round_id}/finish` | `{"hits":[{"object_id":"…","elapsed_ms":1234}]}` | Server-calculated `score`, `target_score`, `won`, and optional `reward` |
| `GET /game-rewards` | None | The authenticated client's unexpired, unredeemed rewards |

Clients can play once per day. Reaching the server-defined target score awards a 2,000 COP reward that expires after seven days. The finish request reports individual object hits; the API validates each object and hit time and calculates the score itself. To reserve a reward for a booking, include its `game_reward_id` in `POST /appointments`; the appointment response reports `subtotal`, `discount`, and `total`. Cancelling the appointment releases an unredeemed reward, while completing the appointment applies the discount to its payment.

### Barber Slot Machine

| Method and path | Request | Successful response |
|---|---|---|
| `GET /games/barber-slots/status` | None | `spins_limit`, `spins_used`, `spins_remaining`, today's `spins`, and available `rewards` |
| `POST /games/barber-slots/spin` | None | Server-generated 3×5 `symbols`, `spin_number`, `spins_remaining`, optional `reward`, and available `rewards` |

Clients get three free spins per day, resetting at midnight in Colombia. The API generates and stores every board, and awards at most one bonus per spin based on the best horizontal run: 3 matching adjacent symbols earn 2,000 COP, 4 earn 4,000 COP, and 5 earn 8,000 COP. Each reward expires after seven days and can be applied to an appointment with `game_reward_id`. Spins do not use bets, purchased credits, or real-money wagering.

### Notifications

| Method and path | Request | Successful response |
|---|---|---|
| `GET /notifications` | None | `notifications` (up to 30 newest items with `id`, `user_id`, `type`, `message`, `read`, `created_at`), `unread_count` |
| `PATCH /notifications/{id}/read` | None | `message`; only the owner can mark an item read (`404` for another user's ID) |
| `PATCH /notifications/read-all` | None | `message`; marks the authenticated user's unread notifications as read |

### Client, administration, and shared routes

Client, administration, and shared routes are listed in the route table above. Their exact request/response fields, status codes, and validation rules are published by `/openapi.json` and the interactive `/docs`; use those definitions rather than guessing fields in the Android client.

JSON request bodies and responses use English field names and values. Unknown fields (including former Spanish aliases) are rejected. Post images use `multipart/form-data` (`content`, optional `image`); JPEG, PNG, and WebP files up to 2 MiB are accepted.

## Tests

```powershell
pytest
```

The test configuration overrides `DATABASE_URL` with a disposable SQLite database in the system temporary directory and removes it after the run. Tests do not use or alter the database configured in `.env`.
Password recovery tests replace SMTP with a test double; they do not send real email.
