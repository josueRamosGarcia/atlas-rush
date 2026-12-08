from datetime import date, datetime, timezone

from fastapi import APIRouter, Depends, Query
from pymongo.database import Database

from app.core.database import get_db
from app.core.errors import error_responses
from app.core.security import get_optional_player
from app.ranking.entity import DailyRanking, LevelRanking, Ranking
from app.ranking.service import RankingService
from app.scores.entity import GameMode

router = APIRouter(prefix="/ranking", tags=["Ranking"])

_OPTIONAL_AUTH = " El token es opcional: si se envía, la respuesta incluye `me` con tu posición."


@router.get(
    "/global",
    response_model=Ranking,
    summary="Ranking global",
    description="Top 50 por puntos totales." + _OPTIONAL_AUTH,
    responses=error_responses(401),
)
def global_ranking(player: dict | None = Depends(get_optional_player), db: Database = Depends(get_db)):
    return RankingService(db).global_ranking(player)


@router.get(
    "/level",
    response_model=LevelRanking,
    summary="Ranking por nivel",
    description="Top 50 con el mejor puntaje de cada jugador en un modo y nivel." + _OPTIONAL_AUTH,
    responses=error_responses(401, 422),
)
def level_ranking(
    mode: GameMode = Query(description="Modo de juego"),
    level: int = Query(ge=1, le=6, description="Nivel (1 a 6)"),
    player: dict | None = Depends(get_optional_player),
    db: Database = Depends(get_db),
):
    return RankingService(db).level_ranking(mode, level, player)


@router.get(
    "/daily",
    response_model=DailyRanking,
    summary="Ranking del reto diario",
    description="Top 50 del reto de una fecha (por defecto, hoy en UTC)." + _OPTIONAL_AUTH,
    responses=error_responses(401, 422),
)
def daily_ranking(
    day: date | None = Query(None, alias="date", description="Fecha UTC `YYYY-MM-DD`"),
    player: dict | None = Depends(get_optional_player),
    db: Database = Depends(get_db),
):
    day = day or datetime.now(timezone.utc).date()
    return RankingService(db).daily_ranking(day.isoformat(), player)
