from fastapi import APIRouter, Depends
from pymongo.database import Database

from app.core.database import get_db
from app.core.errors import error_responses
from app.core.security import get_current_player
from app.events.entity import Achievement, Activity
from app.events.service import EventService

router = APIRouter(tags=["Eventos"])


@router.get(
    "/events/activity",
    response_model=list[Activity],
    summary="Actividad global",
    description="Últimas 20 cosas que pasaron en el juego (logros, 3★, retos diarios). Se llena con eventos de RabbitMQ.",
)
def activity(db: Database = Depends(get_db)):
    return EventService(db).activity(20)


@router.get(
    "/players/me/achievements",
    response_model=list[Achievement],
    summary="Mis logros",
    description="Logros desbloqueados por el jugador autenticado, del más antiguo al más reciente.",
    responses=error_responses(401),
)
def my_achievements(player: dict = Depends(get_current_player), db: Database = Depends(get_db)):
    return EventService(db).achievements(str(player["_id"]))
