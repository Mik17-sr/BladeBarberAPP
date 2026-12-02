import logging
from collections import defaultdict
from pathlib import Path

from sqlalchemy import select
from sqlalchemy.orm import Session

from app.core.config import settings
from app.infrastructure.models import DeviceToken

logger = logging.getLogger(__name__)


def dispatch_pending_notifications(
    db: Session,
    notifications: list[tuple[int, str, str]],
) -> None:
    tokens_by_user: dict[int, list[str]] = defaultdict(list)
    user_ids = {user_id for user_id, _, _ in notifications}
    if not user_ids:
        return

    for user_id, token in db.execute(
        select(DeviceToken.user_id, DeviceToken.token).where(DeviceToken.user_id.in_(user_ids))
    ):
        tokens_by_user[user_id].append(token)
    if not tokens_by_user:
        return

    credentials_file = settings.firebase_service_account_file
    if not credentials_file:
        logger.error(
            "Phone notification delivery is unavailable: "
            "FIREBASE_SERVICE_ACCOUNT_FILE is not configured."
        )
        return

    try:
        from firebase_admin import credentials, get_app, initialize_app, messaging
        from firebase_admin.exceptions import FirebaseError
    except ImportError as exception:
        logger.exception("Firebase Admin SDK is unavailable: %s", exception)
        return

    try:
        try:
            firebase_app = get_app("bladebarber")
        except ValueError:
            firebase_app = initialize_app(
                credentials.Certificate(str(Path(credentials_file))),
                name="bladebarber",
            )

        for user_id, kind, message in notifications:
            tokens = tokens_by_user.get(user_id, [])
            if not tokens:
                continue
            result = messaging.send_each_for_multicast(
                messaging.MulticastMessage(
                    notification=messaging.Notification(
                        title="BladeBarber",
                        body=message,
                    ),
                    data={"type": kind, "message": message},
                    tokens=tokens,
                ),
                app=firebase_app,
            )
            for response in result.responses:
                if not response.success:
                    logger.error(
                        "Could not deliver a phone notification to a registered device: %s",
                        response.exception,
                    )
    except (FirebaseError, OSError, ValueError) as exception:
        logger.exception("Phone notification delivery failed: %s", exception)
