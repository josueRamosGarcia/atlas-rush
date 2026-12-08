from pymongo.database import Database


class DailyRepository:
    def __init__(self, db: Database):
        self.collection = db.daily_results

    def has_played(self, player_id: str, date: str) -> bool:
        return self.collection.count_documents({"player_id": player_id, "date": date}, limit=1) > 0

    def insert(self, result: dict) -> dict:
        """Lanza DuplicateKeyError si ya jugó ese día (índice único)."""
        result["_id"] = self.collection.insert_one(result).inserted_id
        return result
