from datetime import datetime

from pydantic import BaseModel, ConfigDict, Field

# Catálogo de logros: código -> (título en español, título en inglés)
ACHIEVEMENTS: dict[str, tuple[str, str]] = {
    "FIRST_GAME": ("Primera partida", "First game"),
    "PERFECT_LEVEL": ("Nivel perfecto (3★)", "Perfect level (3★)"),
    "COMBO_10": ("Combo x10", "Combo x10"),
    "DAILY_DONE": ("Reto diario completado", "Daily challenge completed"),
    "POINTS_1000": ("1 000 puntos", "1,000 points"),
    "WORLD_EXPLORER": ("Explorador del mundo", "World explorer"),
}


class Achievement(BaseModel):
    model_config = ConfigDict(
        json_schema_extra={
            "examples": [
                {
                    "code": "FIRST_GAME",
                    "title": "Primera partida",
                    "title_en": "First game",
                    "unlocked_at": "2026-12-09T15:00:00Z",
                }
            ]
        }
    )

    code: str
    title: str = Field(description="Título en español")
    title_en: str = Field(description="Título en inglés")
    unlocked_at: datetime


class Activity(BaseModel):
    model_config = ConfigDict(
        json_schema_extra={
            "examples": [
                {
                    "username": "ana_23",
                    "message": "ana_23 consiguió 3★ en Europa",
                    "message_en": "ana_23 got 3★ in Europe",
                    "created_at": "2026-12-09T15:00:00Z",
                }
            ]
        }
    )

    username: str
    message: str = Field(description="Mensaje en español")
    message_en: str = Field(description="Mensaje en inglés")
    created_at: datetime
