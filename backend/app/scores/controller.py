from fastapi import APIRouter, Depends
from pymongo.database import Database

from app.core.database import get_db
from app.core.errors import error_responses
from app.core.security import get_current_player
from app.scores.entity import Score, ScoreRequest, ScoreResponse
from app.scores.service import ScoreService

router = APIRouter(prefix="/scores", tags=["Puntajes"])


@router.post(
    "",
    response_model=ScoreResponse,
    status_code=201,
    summary="Guardar una partida",
    description=(
        "Guarda una partida de campaña. Las estrellas las calcula el servidor: "
        "Game Over = 0, 0 errores = 3, 1 error = 2, 2 errores = 1."
    ),
    responses=error_responses(401, 422),
)
def submit_score(
    request: ScoreRequest,
    player: dict = Depends(get_current_player),
    db: Database = Depends(get_db),
):
    return ScoreService(db).submit(player, request)


@router.get(
    "/me",
    response_model=list[Score],
    summary="Mi historial",
    description="Últimas 50 partidas, de la más reciente a la más antigua.",
    responses=error_responses(401),
)
def my_scores(player: dict = Depends(get_current_player), db: Database = Depends(get_db)):
    return ScoreService(db).history(str(player["_id"]))
