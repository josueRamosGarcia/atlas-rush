from fastapi import APIRouter, Depends
from pymongo.database import Database

from app.core.database import get_db
from app.core.errors import error_responses
from app.core.security import get_current_player
from app.daily.entity import DailyChallenge, DailySubmitRequest, DailySubmitResponse
from app.daily.service import DailyService

router = APIRouter(prefix="/daily", tags=["Reto diario"])


@router.get(
    "",
    response_model=DailyChallenge,
    summary="Reto de hoy",
    description="10 preguntas iguales para todos los jugadores (semilla = fecha UTC), 12 s cada una.",
    responses=error_responses(401),
)
def get_daily(player: dict = Depends(get_current_player), db: Database = Depends(get_db)):
    return DailyService(db).challenge(player)


@router.post(
    "/submit",
    response_model=DailySubmitResponse,
    status_code=201,
    summary="Enviar respuestas del reto",
    description="El servidor califica las respuestas. Solo se permite un envío por jugador y día.",
    responses=error_responses(400, 401, 409, 422),
)
def submit_daily(
    request: DailySubmitRequest,
    player: dict = Depends(get_current_player),
    db: Database = Depends(get_db),
):
    return DailyService(db).submit(player, request)
