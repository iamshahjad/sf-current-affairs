import logging
import os
from typing import Optional
import firebase_admin
from firebase_admin import credentials, messaging
from ..config import get_settings

logger = logging.getLogger("sf.fcm")
_fcm_initialized = False


def _ensure_firebase_app() -> bool:
    global _fcm_initialized
    if _fcm_initialized:
        return True
    settings = get_settings()
    cred_path = settings.firebase_credentials_path
    if not cred_path or not os.path.exists(cred_path):
        logger.warning("Firebase Admin credentials not found at %s; FCM push skipped.", cred_path)
        return False
    if not firebase_admin._apps:
        cred = credentials.Certificate(cred_path)
        firebase_admin.initialize_app(cred)
    _fcm_initialized = True
    return True


def send_topic_notification(
    title: str,
    body: str,
    topic: str = "daily_current_affairs",
    article_id: Optional[str] = None,
) -> dict:
    """Sends a Firebase Cloud Messaging topic push notification."""
    if not _ensure_firebase_app():
        return {"delivered": False, "reason": "Firebase service account not configured"}

    data = {"click_action": "FLUTTER_NOTIFICATION_CLICK"}
    if article_id:
        data["article_id"] = article_id

    message = messaging.Message(
        notification=messaging.Notification(title=title, body=body),
        data=data,
        topic=topic,
    )
    message_id = messaging.send(message)
    return {"delivered": True, "message_id": message_id, "topic": topic}
