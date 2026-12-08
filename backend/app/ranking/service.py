from pymongo.database import Database

from app.players.repository import PlayerRepository
from app.ranking.entity import DailyRanking, LevelRanking, MyPosition, Ranking, RankingEntry
from app.ranking.repository import RankingRepository
from app.scores.entity import GameMode

TOP = 50


def _entries(rows: list[dict], points_field: str = "points") -> list[RankingEntry]:
    return [
        RankingEntry(position=i, username=row["username"], points=row[points_field])
        for i, row in enumerate(rows, start=1)
    ]


class RankingService:
    def __init__(self, db: Database):
        self.repository = RankingRepository(db)
        self.players = PlayerRepository(db)

    def global_ranking(self, player: dict | None) -> Ranking:
        me = None
        if player:
            ahead = self.players.count_ahead(player["total_points"], player["username"])
            me = MyPosition(position=ahead + 1, points=player["total_points"])
        return Ranking(entries=_entries(self.players.top_by_points(TOP), "total_points"), me=me)

    def level_ranking(self, mode: GameMode, level: int, player: dict | None) -> LevelRanking:
        rows = self.repository.best_by_level(mode.value, level)
        me = None
        if player:
            player_id = str(player["_id"])
            me = next(
                (
                    MyPosition(position=i, points=row["points"])
                    for i, row in enumerate(rows, start=1)
                    if row["_id"] == player_id
                ),
                None,
            )
        return LevelRanking(mode=mode, level=level, entries=_entries(rows[:TOP]), me=me)

    def daily_ranking(self, date: str, player: dict | None) -> DailyRanking:
        me = None
        if player:
            result = self.repository.daily_result(date, str(player["_id"]))
            if result:
                me = MyPosition(position=self.daily_position(result), points=result["points"])
        return DailyRanking(date=date, entries=_entries(self.repository.daily_top(date, TOP)), me=me)

    def daily_position(self, result: dict) -> int:
        return self.repository.daily_count_ahead(result["date"], result["points"], result["username"]) + 1
