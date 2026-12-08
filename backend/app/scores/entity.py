from datetime import datetime
from enum import Enum

from pydantic import BaseModel, ConfigDict, Field, model_validator

MAX_POINTS_PER_QUESTION = 750


class QuestionType(str, Enum):
    FLAG_TO_COUNTRY = "FLAG_TO_COUNTRY"
    COUNTRY_TO_CAPITAL = "COUNTRY_TO_CAPITAL"
    COUNTRY_TO_FLAG = "COUNTRY_TO_FLAG"


class GameMode(str, Enum):
    FLAG_TO_COUNTRY = "FLAG_TO_COUNTRY"
    COUNTRY_TO_CAPITAL = "COUNTRY_TO_CAPITAL"
    COUNTRY_TO_FLAG = "COUNTRY_TO_FLAG"
    MIXED = "MIXED"


class ScoreRequest(BaseModel):
    model_config = ConfigDict(
        json_schema_extra={
            "examples": [
                {
                    "mode": "FLAG_TO_COUNTRY",
                    "level": 1,
                    "correct": 9,
                    "total": 10,
                    "points": 3200,
                    "max_combo": 7,
                    "game_over": False,
                    "duration_sec": 74,
                }
            ]
        }
    )

    mode: GameMode
    level: int = Field(ge=1, le=6)
    correct: int = Field(ge=0, le=15)
    total: int = Field(ge=0, le=15)
    points: int = Field(ge=0)
    max_combo: int = Field(ge=0)
    game_over: bool
    duration_sec: int = Field(ge=0)

    @model_validator(mode="after")
    def check_consistency(self):
        if self.correct > self.total:
            raise ValueError("correct no puede ser mayor que total")
        if self.max_combo > self.correct:
            raise ValueError("max_combo no puede ser mayor que correct")
        if self.points > self.total * MAX_POINTS_PER_QUESTION:
            raise ValueError("points supera el máximo posible")
        return self


class Score(BaseModel):
    id: str
    mode: GameMode
    level: int
    correct: int
    total: int
    points: int
    max_combo: int
    stars: int
    game_over: bool
    duration_sec: int
    created_at: datetime


class ScoreResponse(BaseModel):
    score: Score
    stars: int
    new_total_points: int
    title: str
