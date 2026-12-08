from pydantic import BaseModel, ConfigDict

from app.scores.entity import GameMode


class RankingEntry(BaseModel):
    position: int
    username: str
    points: int


class MyPosition(BaseModel):
    position: int
    points: int


class Ranking(BaseModel):
    model_config = ConfigDict(
        json_schema_extra={
            "examples": [
                {
                    "entries": [
                        {"position": 1, "username": "ana_23", "points": 6450},
                        {"position": 2, "username": "beto", "points": 5100},
                    ],
                    "me": {"position": 2, "points": 5100},
                }
            ]
        }
    )

    entries: list[RankingEntry]
    me: MyPosition | None = None


class LevelRanking(Ranking):
    mode: GameMode
    level: int


class DailyRanking(Ranking):
    date: str
