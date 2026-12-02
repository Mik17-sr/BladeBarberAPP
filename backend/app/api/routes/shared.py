import uuid
from datetime import date
from pathlib import Path
import logging

from fastapi import APIRouter, Depends, File, Form, HTTPException, UploadFile, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.api.dependencies import get_current_user
from app.api.schemas import DeviceTokenInput
from app.application.common import require_record
from app.infrastructure.database import get_db
from app.infrastructure.media_storage import (
    MediaStorageError,
    MediaStorageNotConfigured,
    delete_media,
    public_media_url,
    upload_media,
)
from app.infrastructure.models import DeviceToken, Image, Wall, Notification, Post, User

router = APIRouter(tags=["Posts and notifications"])
IMAGE_DIR = Path(__file__).resolve().parents[3] / "storage" / 'posts'
MAX_IMAGE_BYTES = 2 * 1024 * 1024
ALLOWED_IMAGE_TYPES = {"image/jpeg": ".jpg", "image/png": ".png", "image/webp": ".webp"}
logger = logging.getLogger(__name__)


async def _read_image(image: UploadFile) -> tuple[bytes, str]:
    extension = ALLOWED_IMAGE_TYPES.get(image.content_type or "")
    if extension is None:
        raise HTTPException(
            status.HTTP_415_UNSUPPORTED_MEDIA_TYPE,
            'Image format is not supported.',
        )
    image_bytes = await image.read(MAX_IMAGE_BYTES + 1)
    if len(image_bytes) > MAX_IMAGE_BYTES:
        raise HTTPException(
            status.HTTP_413_REQUEST_ENTITY_TOO_LARGE,
            'The image exceeds 2 MB.',
        )
    return image_bytes, extension


def _is_storage_object(value: str) -> bool:
    return value.startswith(("posts/", "profiles/"))


def _storage_error_response(exception: Exception) -> HTTPException:
    if isinstance(exception, MediaStorageNotConfigured):
        return HTTPException(
            status.HTTP_503_SERVICE_UNAVAILABLE,
            "Image storage is not configured on the server.",
        )
    return HTTPException(
        status.HTTP_502_BAD_GATEWAY,
        "The image could not be stored. Please try again.",
    )


async def _delete_uploaded_object(object_path: str) -> None:
    try:
        await delete_media(object_path)
    except (MediaStorageError, MediaStorageNotConfigured):
        logger.exception("Could not clean up Supabase Storage object %s", object_path)


def _stored_image_path(image_path: str) -> Path | None:
    if not image_path.startswith("publicaciones/"):
        return None
    path = (IMAGE_DIR / Path(image_path).name).resolve()
    return path if path.parent == IMAGE_DIR.resolve() else None


@router.get("/posts")
def list_posts(db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    rows = db.scalars(select(Post).order_by(Post.date.desc(), Post.post_id.desc())).all()
    posts = []
    for post in rows:
        wall = db.get(Wall, post.wall_id)
        author = db.get(User, wall.user_id) if wall is not None else None
        posts.append({
            "post_id": post.post_id,
            "content": post.content,
            "date": post.date.isoformat(),
            "author": author.name if author is not None else "BladeBarber",
            "can_edit": user.role == "admin" or (wall is not None and wall.user_id == user.user_id),
            "images": [
                public_media_url(image.image)
                for image in db.scalars(select(Image).where(Image.post_id == post.post_id)).all()
            ],
        })
    return posts


@router.post("/posts", status_code=status.HTTP_201_CREATED)
async def create_post(
    content: str = Form(..., min_length=1),
    image: UploadFile | None = File(default=None),
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    wall = db.scalar(select(Wall).where(Wall.user_id == user.user_id))
    if wall is None:
        wall = Wall(user_id=user.user_id)
        db.add(wall)
        db.flush()
    post = Post(wall_id=wall.wall_id, content=content, date=date.today())
    db.add(post)
    db.flush()
    stored_object = None
    try:
        if image is not None and image.filename:
            image_bytes, extension = await _read_image(image)
            object_path = f"posts/{uuid.uuid4().hex}{extension}"
            await upload_media(object_path, image_bytes, image.content_type or "")
            stored_object = object_path
            db.add(Image(post_id=post.post_id, image=object_path))
        db.commit()
        db.refresh(post)
    except (MediaStorageError, MediaStorageNotConfigured) as exception:
        db.rollback()
        if stored_object:
            await _delete_uploaded_object(stored_object)
        raise _storage_error_response(exception) from exception
    except Exception:
        db.rollback()
        if stored_object:
            await _delete_uploaded_object(stored_object)
        raise
    return {"message": 'Post created.', 'post_id': post.post_id}


def _delete_post_image(db: Session, post_id: int) -> tuple[list[Path], list[str]]:
    stored_paths = []
    storage_objects = []
    for image in db.scalars(select(Image).where(Image.post_id == post_id)).all():
        if image.image:
            if _is_storage_object(image.image):
                storage_objects.append(image.image)
            else:
                path = _stored_image_path(image.image)
                if path:
                    stored_paths.append(path)
        db.delete(image)
    return stored_paths, storage_objects


def _check_post_permission(post: Post, user: User, db: Session) -> None:
    wall = db.get(Wall, post.wall_id)
    if user.role != "admin" and (wall is None or wall.user_id != user.user_id):
        raise HTTPException(status.HTTP_403_FORBIDDEN, 'You cannot modify this post.')


@router.delete("/posts/{id}")
async def delete_post(id: int, db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    post = require_record(db.get(Post, id), "Post not found.")
    _check_post_permission(post, user, db)
    stored_paths, storage_objects = _delete_post_image(db, id)
    db.delete(post)
    db.commit()
    for path in stored_paths:
        if path.is_file():
            path.unlink()
    cleanup_pending = False
    for object_path in storage_objects:
        try:
            await delete_media(object_path)
        except (MediaStorageError, MediaStorageNotConfigured):
            logger.exception("Could not delete Supabase Storage object %s", object_path)
            cleanup_pending = True
    if cleanup_pending:
        return {"message": "Post deleted.", "storage_cleanup_pending": True}
    return {"message": 'Post deleted.'}


@router.put("/posts/{id}")
async def update_post(
    id: int,
    content: str = Form(..., min_length=1),
    image: UploadFile | None = File(default=None),
    db: Session = Depends(get_db), user: User = Depends(get_current_user),
):
    post = require_record(db.get(Post, id), "Post not found.")
    _check_post_permission(post, user, db)
    post.content = content
    stored_object = None
    old_paths = []
    old_objects = []
    try:
        if image is not None and image.filename:
            image_bytes, extension = await _read_image(image)
            image_path = f"posts/{uuid.uuid4().hex}{extension}"
            await upload_media(image_path, image_bytes, image.content_type or "")
            stored_object = image_path
            old_images = db.scalars(select(Image).where(Image.post_id == id)).all()
            for item in old_images:
                if not item.image:
                    continue
                if _is_storage_object(item.image):
                    old_objects.append(item.image)
                else:
                    path = _stored_image_path(item.image)
                    if path:
                        old_paths.append(path)
            for old_image in old_images:
                db.delete(old_image)
            db.add(Image(post_id=id, image=image_path))
        db.commit()
    except (MediaStorageError, MediaStorageNotConfigured) as exception:
        db.rollback()
        if stored_object:
            await _delete_uploaded_object(stored_object)
        raise _storage_error_response(exception) from exception
    except Exception:
        db.rollback()
        if stored_object:
            await _delete_uploaded_object(stored_object)
        raise
    for old_path in old_paths:
        if old_path.is_file():
            old_path.unlink()
    cleanup_pending = False
    for object_path in old_objects:
        try:
            await delete_media(object_path)
        except (MediaStorageError, MediaStorageNotConfigured):
            logger.exception("Could not delete Supabase Storage object %s", object_path)
            cleanup_pending = True
    if cleanup_pending:
        return {"message": "Post updated.", "post_id": id, "storage_cleanup_pending": True}
    return {"message": 'Post updated.', 'post_id': id}


@router.put("/profile/photo")
async def upload_profile_photo(
    image: UploadFile = File(...),
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    image_bytes, extension = await _read_image(image)
    object_path = f"profiles/{user.user_id}/{uuid.uuid4().hex}{extension}"
    try:
        await upload_media(object_path, image_bytes, image.content_type or "")
    except (MediaStorageError, MediaStorageNotConfigured) as exception:
        raise _storage_error_response(exception) from exception

    previous_photo = user.photo
    user.photo = object_path
    try:
        db.commit()
        db.refresh(user)
    except Exception:
        db.rollback()
        await _delete_uploaded_object(object_path)
        raise

    cleanup_pending = False
    if previous_photo and _is_storage_object(previous_photo):
        try:
            await delete_media(previous_photo)
        except (MediaStorageError, MediaStorageNotConfigured):
            logger.exception("Could not delete previous profile image %s", previous_photo)
            cleanup_pending = True
    response = {"message": "Profile photo updated.", "photo": public_media_url(user.photo)}
    if cleanup_pending:
        response["storage_cleanup_pending"] = True
    return response


@router.get("/notifications")
def notifications(db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    rows = db.scalars(select(Notification).where(
        Notification.user_id == user.user_id
    ).order_by(Notification.created_at.desc()).limit(30)).all()
    return {
        'notifications': [
            {"id": row.id, 'user_id': row.user_id, 'type': row.type,
             'message': row.message, 'read': row.read,
             "created_at": row.created_at.isoformat()}
            for row in rows
        ],
        'unread_count': sum(not row.read for row in rows),
    }


@router.put("/notifications/device-token")
def register_device_token(
    payload: DeviceTokenInput,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    device_token = db.scalar(select(DeviceToken).where(DeviceToken.token == payload.token))
    if device_token is None:
        db.add(DeviceToken(user_id=user.user_id, token=payload.token))
    else:
        device_token.user_id = user.user_id
    db.commit()
    return {"message": "Device registered for phone notifications."}


@router.delete("/notifications/device-token")
def unregister_device_token(
    payload: DeviceTokenInput,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    db.query(DeviceToken).filter(
        DeviceToken.user_id == user.user_id,
        DeviceToken.token == payload.token,
    ).delete(synchronize_session=False)
    db.commit()
    return {"message": "Device unregistered from phone notifications."}


@router.patch("/notifications/read-all")
def read_all_notifications(db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    db.query(Notification).filter(
        Notification.user_id == user.user_id, Notification.read.is_(False)
    ).update({'read': True})
    db.commit()
    return {"message": 'All notifications marked as read.'}


@router.patch("/notifications/{id}/read")
def read_notification(id: int, db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    notification = db.scalar(select(Notification).where(
        Notification.id == id, Notification.user_id == user.user_id
    ))
    require_record(notification, "Notification not found.")
    notification.read = True
    db.commit()
    return {"message": 'Notification marked as read.'}

