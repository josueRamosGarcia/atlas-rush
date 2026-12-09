from pymongo.database import Database


class ScoreRepository:
    def __init__(self, db: Database):
        self.collection = db.scores

    def insert(self, score: dict) -> dict:
        score["_id"] = self.collection.insert_one(score).inserted_id
        return score

    def latest(self, player_id: str, limit: int) -> list[dict]:
        return list(self.collection.find({"player_id": player_id}).sort([("created_at", -1), ("_id", -1)]).limit(limit))

    def best_stars(self, player_id: str) -> list[dict]:
        return list(
            self.collection.aggregate(
                [
                    {"$match": {"player_id": player_id}},
                    {"$group": {"_id": {"mode": "$mode", "level": "$level"}, "stars": {"$max": "$stars"}}},
                ]
            )
        )
