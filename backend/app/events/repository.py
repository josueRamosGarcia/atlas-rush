from datetime import datetime, timezone

from pymongo.database import Database
from pymongo.errors import DuplicateKeyError


class EventRepository:
    def __init__(self, db: Database):
        self.achievements = db.achievements
        self.activity = db.activity

    def unlock(self, player_id: str, code: str, title: str, title_en: str) -> bool:
        """Guarda el logro. Devuelve False si ya lo tenía (idempotente por índice único)."""
        try:
            self.achievements.insert_one(
                {
                    "player_id": player_id,
                    "code": code,
                    "title": title,
                    "title_en": title_en,
                    "unlocked_at": datetime.now(timezone.utc),
                }
            )
            return True
        except DuplicateKeyError:
            return False

    def achievements_of(self, player_id: str) -> list[dict]:
        return list(self.achievements.find({"player_id": player_id}).sort("unlocked_at", 1))

    def add_activity(self, username: str, message: str, message_en: str) -> None:
        self.activity.insert_one(
            {
                "username": username,
                "message": message,
                "message_en": message_en,
                "created_at": datetime.now(timezone.utc),
            }
        )

    def latest_activity(self, limit: int) -> list[dict]:
        return list(self.activity.find().sort("created_at", -1).limit(limit))
