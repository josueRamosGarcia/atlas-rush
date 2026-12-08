"""Configuración leída de variables de entorno (o de backend/.env en local)."""

from functools import lru_cache
from pathlib import Path

from pydantic_settings import BaseSettings, SettingsConfigDict

ENV_FILE = Path(__file__).resolve().parents[2] / ".env"


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=ENV_FILE, env_file_encoding="utf-8-sig", extra="ignore")

    mongodb_uri: str
    mongodb_db: str = "atlasrush"
    jwt_secret: str
    jwt_expire_days: int = 30
    cloudamqp_url: str = ""


@lru_cache
def get_settings() -> Settings:
    return Settings()
