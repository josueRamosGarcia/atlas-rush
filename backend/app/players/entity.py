from datetime import datetime

from pydantic import BaseModel, ConfigDict, Field


class PlayerProfile(BaseModel):
    model_config = ConfigDict(
        json_schema_extra={
            "examples": [
                {
                    "id": "665f1c2e9b1d8a0012a4b7c1",
                    "username": "ana_23",
                    "created_at": "2026-12-07T18:30:00Z",
                    "total_points": 6450,
                    "games_played": 4,
                    "correct_answers": 31,
                    "total_answers": 40,
                    "best_combo": 8,
                    "title": "Explorador",
                    "accuracy": 77.5,
                }
            ]
        }
    )

    id: str
    username: str
    created_at: datetime
    total_points: int
    games_played: int
    correct_answers: int
    total_answers: int
    best_combo: int
    title: str = Field(description="Título según los puntos totales")
    accuracy: float = Field(description="Porcentaje de aciertos (0 a 100)")
