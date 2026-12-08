from datetime import datetime, timezone

from bson import ObjectId
from pymongo.database import Database


class PlayerRepository:
    def __init__(self, db: Database):
        self.collection = db.players

    def create(self, username: str, password_hash: str) -> dict:
        """Lanza DuplicateKeyError si el usuario ya existe (índice único)."""
        player = {
            "username": username,
            "password_hash": password_hash,
            "created_at": datetime.now(timezone.utc),
            "total_points": 0,
            "games_played": 0,
            "correct_answers": 0,
            "total_answers": 0,
            "best_combo": 0,
        }
        player["_id"] = self.collection.insert_one(player).inserted_id
        return player

    def find_by_username(self, username: str) -> dict | None:
        return self.collection.find_one({"username": username})

    def find_by_id(self, player_id: str) -> dict | None:
        if not ObjectId.is_valid(player_id):
            return None
        return self.collection.find_one({"_id": ObjectId(player_id)})

    def add_game(self, player_id: ObjectId, points: int, correct: int, total: int, max_combo: int) -> dict:
        """Suma una partida a las estadísticas y devuelve el jugador actualizado."""
        self.collection.update_one(
            {"_id": player_id},
            {
                "$inc": {
                    "total_points": points,
                    "games_played": 1,
                    "correct_answers": correct,
                    "total_answers": total,
                },
                "$max": {"best_combo": max_combo},
            },
        )
        return self.collection.find_one({"_id": player_id})

    def top_by_points(self, limit: int) -> list[dict]:
        cursor = self.collection.find({}, {"username": 1, "total_points": 1})
        return list(cursor.sort([("total_points", -1), ("username", 1)]).limit(limit))

    def count_ahead(self, points: int, username: str) -> int:
        return self.collection.count_documents(
            {"$or": [{"total_points": {"$gt": points}}, {"total_points": points, "username": {"$lt": username}}]}
        )
