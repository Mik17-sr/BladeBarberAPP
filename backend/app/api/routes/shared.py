import uuid
from datetime import date
from pathlib import Path

from fastapi import APIRouter, Depends, File, Form, HTTPException, UploadFile, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.api.dependencies import get_current_user
from app.application.common import require_record
from app.infrastructure.database import get_db
from app.infrastructure.models import Image, Wall, Notification, Post, User

router = APIRouter(tags=["Posts and notifications"])
IMAGE_DIR = Path(__file__).resolve().parents[3] / "storage" / 'posts'
MAX_IMAGE_BYTES = 2 * 1024 * 1024
ALLOWED_IMAGE_TYPES = {"image/jpeg": ".jpg", "image/png": ".png", "image/webp": ".webp"}


<<<<<<< HEAD
@router.get("/posts")
def list_posts(db: Session = Depends(get_db), _: User = Depends(get_current_user)):
    rows = db.scalars(select(Post).order_by(Post.date.desc(), Post.post_id.desc())).all()
    return [
        {
            "post_id": post.post_id,
            "content": post.content,
            "date": post.date.isoformat(),
            "author": (
                db.get(User, wall.user_id).name
                if (wall := db.get(Wall, post.wall_id)) is not None
                and db.get(User, wall.user_id) is not None
                else "BladeBarber"
            ),
            "images": [
                image.image
                for image in db.scalars(select(Image).where(Image.post_id == post.post_id)).all()
            ],
        }
        for post in rows
    ]


=======
>>>>>>> main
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
    stored_path = None
    try:
        if image is not None and image.filename:
            extension = ALLOWED_IMAGE_TYPES.get(image.content_type or "")
            if extension is None:
                raise HTTPException(status.HTTP_415_UNSUPPORTED_MEDIA_TYPE, 'Image format is not supported.')
            image_bytes = await image.read(MAX_IMAGE_BYTES + 1)
            if len(image_bytes) > MAX_IMAGE_BYTES:
                raise HTTPException(status.HTTP_413_REQUEST_ENTITY_TOO_LARGE, 'The image exceeds 2 MB.')
            IMAGE_DIR.mkdir(parents=True, exist_ok=True)
            filename = f"{uuid.uuid4().hex}{extension}"
            stored_path = IMAGE_DIR / filename
            stored_path.write_bytes(image_bytes)
            db.add(Image(post_id=post.post_id, image=f"publicaciones/{filename}"))
        db.commit()
        db.refresh(post)
    except Exception:
        db.rollback()
        if stored_path and stored_path.exists():
            stored_path.unlink()
        raise
    return {"message": 'Post created.', 'post_id': post.post_id}


def _delete_post_image(db: Session, post_id: int) -> None:
    for image in db.scalars(select(Image).where(Image.post_id == post_id)).all():
        if image.image:
            path = (IMAGE_DIR.parent / image.image).resolve()
            if path.parent == IMAGE_DIR.resolve() and path.is_file():
                path.unlink()
        db.delete(image)


def _check_post_permission(post: Post, user: User, db: Session) -> None:
    wall = db.get(Wall, post.wall_id)
    if user.role != "admin" and (wall is None or wall.user_id != user.user_id):
        raise HTTPException(status.HTTP_403_FORBIDDEN, 'You cannot modify this post.')


@router.delete("/posts/{id}")
def delete_post(id: int, db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    post = require_record(db.get(Post, id), "Post not found.")
    _check_post_permission(post, user, db)
    _delete_post_image(db, id)
    db.delete(post)
    db.commit()
    return {"message": 'Post deleted.'}


@router.put("/posts/{id}")
def update_post(
    id: int, content: str = Form(..., min_length=1),
    db: Session = Depends(get_db), user: User = Depends(get_current_user),
):
    post = require_record(db.get(Post, id), "Post not found.")
    _check_post_permission(post, user, db)
    post.content = content
    db.commit()
    return {"message": 'Post updated.', 'post_id': id}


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

