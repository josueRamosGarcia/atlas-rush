"""Conexión a MongoDB e índices."""

from functools import lru_cache

from pymongo import ASCENDING, DESCENDING, MongoClient
from pymongo.database import Database

from app.core.config import get_settings


@lru_cache
def get_client() -> MongoClient:
    return MongoClient(get_settings().mongodb_uri, tz_aware=True, serverSelectionTimeoutMS=10_000)


def get_db() -> Database:
    """Dependencia de FastAPI. Los tests la reemplazan por mongomock."""
    return get_client()[get_settings().mongodb_db]


def ensure_indexes(db: Database) -> None:
    db.players.create_index("username", unique=True)
    db.players.create_index([("total_points", DESCENDING)])
    db.countries.create_index("region")
    db.scores.create_index([("player_id", ASCENDING), ("created_at", DESCENDING)])
    db.scores.create_index([("mode", ASCENDING), ("level", ASCENDING), ("points", DESCENDING)])
    db.daily_results.create_index([("player_id", ASCENDING), ("date", ASCENDING)], unique=True)
    db.daily_results.create_index([("date", ASCENDING), ("points", DESCENDING)])
    db.achievements.create_index([("player_id", ASCENDING), ("code", ASCENDING)], unique=True)
    db.activity.create_index([("created_at", DESCENDING)])
