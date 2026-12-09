"""Reglas de puntuación (§1.4 del plan) y guardado de partidas."""

from datetime import datetime, timezone

from pymongo.database import Database

from app.events.publisher import publish
from app.players.repository import PlayerRepository
from app.players.service import title_for
from app.scores.entity import Score, ScoreRequest, ScoreResponse
from app.scores.repository import ScoreRepository

LIVES = 3


def multiplier(streak: int) -> int:
    """`streak` = aciertos seguidos ANTES de la pregunta actual."""
    if streak >= 6:
        return 3
    return 2 if streak >= 3 else 1


def points_for(seconds_left: int, streak: int) -> int:
    return (100 + 10 * seconds_left) * multiplier(streak)


def stars_for(correct: int, total: int, game_over: bool) -> int:
    wrong = total - correct
    if game_over or total == 0 or wrong >= LIVES:
        return 0
    if wrong == 0:
        return 3
    return 2 if wrong == 1 else 1


def to_score(document: dict) -> Score:
    data = {key: value for key, value in document.items() if key in Score.model_fields}
    return Score(**data, id=str(document["_id"]))


class ScoreService:
    def __init__(self, db: Database):
        self.scores = ScoreRepository(db)
        self.players = PlayerRepository(db)
        self.db = db

    def submit(self, player: dict, request: ScoreRequest) -> ScoreResponse:
        stars = stars_for(request.correct, request.total, request.game_over)
        document = self.scores.insert(
            {
                "player_id": str(player["_id"]),
                "username": player["username"],
                **request.model_dump(mode="json"),
                "stars": stars,
                "created_at": datetime.now(timezone.utc),
            }
        )
        updated = self.players.add_game(
            player["_id"], request.points, request.correct, request.total, request.max_combo
        )
        publish(
            self.db,
            {
                "type": "score.submitted",
                "player_id": str(player["_id"]),
                "username": player["username"],
                "mode": request.mode.value,
                "level": request.level,
                "stars": stars,
                "max_combo": request.max_combo,
                "points": request.points,
                "total_points": updated["total_points"],
            },
        )
        return ScoreResponse(
            score=to_score(document),
            stars=stars,
            new_total_points=updated["total_points"],
            title=title_for(updated["total_points"]),
        )

    def history(self, player_id: str) -> list[Score]:
        return [to_score(document) for document in self.scores.latest(player_id, 50)]

    def progress(self, player_id: str) -> dict[str, dict[str, int]]:
        result: dict[str, dict[str, int]] = {}
        for row in self.scores.best_stars(player_id):
            result.setdefault(row["_id"]["mode"], {})[str(row["_id"]["level"])] = row["stars"]
        return result
