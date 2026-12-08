from fastapi import APIRouter, Depends
from pymongo.database import Database

from app.core.database import get_db
from app.core.errors import error_responses
from app.core.security import get_current_player
from app.players.entity import PlayerProfile
from app.players.service import to_profile
from app.scores.service import ScoreService

router = APIRouter(prefix="/players", tags=["Jugadores"])


@router.get(
    "/me",
    response_model=PlayerProfile,
    summary="Mi perfil",
    description="Perfil, estadísticas, título y precisión del jugador autenticado.",
    responses=error_responses(401),
)
def me(player: dict = Depends(get_current_player)):
    return to_profile(player)


@router.get(
    "/me/progress",
    response_model=dict[str, dict[str, int]],
    summary="Mi progreso de campaña",
    description="Mejores estrellas por modo y nivel. Los niveles sin jugar no aparecen.",
    responses={
        200: {"content": {"application/json": {"example": {"FLAG_TO_COUNTRY": {"1": 3, "2": 1}}}}},
        **error_responses(401),
    },
)
def progress(player: dict = Depends(get_current_player), db: Database = Depends(get_db)):
    return ScoreService(db).progress(str(player["_id"]))
