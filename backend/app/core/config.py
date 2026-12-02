from functools import lru_cache
from pathlib import Path

from pydantic_settings import BaseSettings, SettingsConfigDict


BACKEND_DIR = Path(__file__).resolve().parents[2]


class Settings(BaseSettings):
    app_env: str = "development"
    database_url: str
    direct_url: str | None = None
    jwt_secret_key: str = "development-only-change-this-secret-before-production"
    access_token_minutes: int = 60
    cors_origins: str = ""
    smtp_host: str | None = None
    smtp_port: int = 587
    smtp_username: str | None = None
    smtp_password: str | None = None
    smtp_from: str | None = None
    supabase_url: str | None = None
    supabase_service_role_key: str | None = None
    supabase_media_bucket: str = "bladebarber-media"
    firebase_service_account_file: str | None = None

    model_config = SettingsConfigDict(
        env_file=BACKEND_DIR / ".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )

    @property
    def allowed_origins(self) -> list[str]:
        return [origin.strip() for origin in self.cors_origins.split(",") if origin.strip()]

    def validate_security(self) -> None:
        if self.app_env == "production" and (
            len(self.jwt_secret_key) < 32
            or self.jwt_secret_key.startswith(("development-only", "change-this"))
        ):
            raise ValueError("JWT_SECRET_KEY must be a strong, unique secret in production")


@lru_cache
def get_settings() -> Settings:
    return Settings()


settings = get_settings()
