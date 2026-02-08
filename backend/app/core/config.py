from pydantic_settings import BaseSettings
from functools import lru_cache

class Settings(BaseSettings):
    app_name: str = "TattooStudio API"
    app_version: str = "1.0.0"
    debug: bool = False

    database_url: str = "postgresql+asyncpg://tattoo_user:tattoo_pass@localhost:5432/tattoo_db"

    secret_key: str
    algorithm: str = "HS256"
    access_token_expire_minutes: int = 30
    refresh_token_expire_days: int = 7

    upload_dir: str = "./uploads"
    max_file_size_mb: int = 10

    fcm_api_key: str = ""
    fcm_project_id: str = ""

    cors_origins: str = "http://localhost:3000,http://localhost:8000,http://127.0.0.1:3000"

    smtp_host: str = "smtp.gmail.com"
    smtp_port: int = 587
    smtp_user: str = ""
    smtp_pass: str = ""
    smtp_from: str = "Tattoo Studio <noreply@example.com>"
    use_mock_email: bool = True

    default_admin_email: str = ""
    default_admin_password: str = ""

    class Config:
        env_file = ".env"
        env_file_encoding = "utf-8"

@lru_cache()
def get_settings() -> Settings:
    return Settings()

settings = get_settings()
