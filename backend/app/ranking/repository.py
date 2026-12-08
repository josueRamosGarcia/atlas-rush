from pymongo.database import Database


class RankingRepository:
    def __init__(self, db: Database):
        self.scores = db.scores
        self.daily_results = db.daily_results

    def best_by_level(self, mode: str, level: int) -> list[dict]:
        """Mejor puntaje de cada jugador en el nivel, ya ordenado."""
        return list(
            self.scores.aggregate(
                [
                    {"$match": {"mode": mode, "level": level}},
                    {
                        "$group": {
                            "_id": "$player_id",
                            "username": {"$first": "$username"},
                            "points": {"$max": "$points"},
                        }
                    },
                    {"$sort": {"points": -1, "username": 1}},
                ]
            )
        )

    def daily_top(self, date: str, limit: int) -> list[dict]:
        cursor = self.daily_results.find({"date": date})
        return list(cursor.sort([("points", -1), ("username", 1)]).limit(limit))

    def daily_result(self, date: str, player_id: str) -> dict | None:
        return self.daily_results.find_one({"date": date, "player_id": player_id})

    def daily_count_ahead(self, date: str, points: int, username: str) -> int:
        return self.daily_results.count_documents(
            {
                "date": date,
                "$or": [{"points": {"$gt": points}}, {"points": points, "username": {"$lt": username}}],
            }
        )
