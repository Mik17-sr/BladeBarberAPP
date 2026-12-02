from urllib.parse import quote

import httpx

from app.core.config import settings


class MediaStorageNotConfigured(RuntimeError):
    pass


class MediaStorageError(RuntimeError):
    pass


def _storage_credentials() -> tuple[str, str, str]:
    if not settings.supabase_url or not settings.supabase_service_role_key:
        raise MediaStorageNotConfigured(
            "SUPABASE_URL and SUPABASE_SERVICE_ROLE_KEY are required for media uploads."
        )
    return (
        settings.supabase_url.rstrip("/"),
        settings.supabase_service_role_key,
        settings.supabase_media_bucket,
    )


def public_media_url(value: str | None) -> str | None:
    if not value or value.startswith(("http://", "https://", "publicaciones/")):
        return value
    base_url, _, bucket = _storage_credentials()
    object_path = quote(value, safe="/")
    return f"{base_url}/storage/v1/object/public/{quote(bucket, safe='')}/{object_path}"


async def upload_media(object_path: str, content: bytes, content_type: str) -> None:
    base_url, service_key, bucket = _storage_credentials()
    url = (
        f"{base_url}/storage/v1/object/{quote(bucket, safe='')}/"
        f"{quote(object_path, safe='/')}"
    )
    headers = {
        "apikey": service_key,
        "Authorization": f"Bearer {service_key}",
        "Content-Type": content_type,
        "x-upsert": "true",
    }
    try:
        async with httpx.AsyncClient(timeout=20) as client:
            response = await client.post(url, content=content, headers=headers)
            response.raise_for_status()
    except httpx.HTTPStatusError as exception:
        raise MediaStorageError(
            f"Supabase Storage rejected the upload with status {exception.response.status_code}."
        ) from exception
    except httpx.RequestError as exception:
        raise MediaStorageError("Supabase Storage could not be reached.") from exception


async def delete_media(object_path: str) -> None:
    base_url, service_key, bucket = _storage_credentials()
    url = f"{base_url}/storage/v1/object/{quote(bucket, safe='')}"
    headers = {
        "apikey": service_key,
        "Authorization": f"Bearer {service_key}",
    }
    try:
        async with httpx.AsyncClient(timeout=20) as client:
            response = await client.request(
                "DELETE",
                url,
                json={"prefixes": [object_path]},
                headers=headers,
            )
            response.raise_for_status()
    except httpx.HTTPStatusError as exception:
        raise MediaStorageError(
            f"Supabase Storage rejected the delete with status {exception.response.status_code}."
        ) from exception
    except httpx.RequestError as exception:
        raise MediaStorageError("Supabase Storage could not be reached.") from exception
