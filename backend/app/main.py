"""Punto de entrada de la API de Atlas Rush."""

import logging
from contextlib import asynccontextmanager
from datetime import datetime, timezone

from fastapi import FastAPI
from fastapi.responses import RedirectResponse
from pydantic import BaseModel

from app.auth.controller import router as auth_router
from app.core.config import get_settings
from app.core.database import ensure_indexes, get_db
from app.core.errors import register_error_handlers
from app.countries.controller import router as countries_router
from app.countries.service import CountryService
from app.daily.controller import router as daily_router
from app.events.consumer import EventConsumer
from app.events.controller import router as events_router
from app.events.publisher import broker_enabled
from app.players.controller import router as players_router
from app.ranking.controller import router as ranking_router
from app.scores.controller import router as scores_router

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s: %(message)s")

DESCRIPTION = """
API del juego de geografía **Atlas Rush**: cuentas, países, puntajes, ranking y reto diario.

## Autenticación
1. Crea una cuenta en `POST /auth/register` (o entra con `POST /auth/login`).
2. Copia el `access_token` de la respuesta.
3. Pulsa **Authorize** (arriba a la derecha), pega el token y confirma.

Los endpoints con candado usan ese token. En los rankings es opcional.

## Errores
Siempre en formato `{"detail": "mensaje"}`.
"""

TAGS = [
    {"name": "Sistema", "description": "Estado del servidor."},
    {"name": "Autenticación", "description": "Registro e inicio de sesión (JWT)."},
    {"name": "Jugadores", "description": "Perfil y progreso del jugador autenticado."},
    {"name": "Países", "description": "Catálogo de países, capitales y regiones."},
    {"name": "Puntajes", "description": "Partidas de campaña e historial."},
    {"name": "Ranking", "description": "Clasificaciones global, por nivel y diaria."},
    {"name": "Reto diario", "description": "Mismas 10 preguntas para todos, calificadas en el servidor."},
    {"name": "Eventos", "description": "Logros y actividad global, generados con eventos de RabbitMQ."},
]


@asynccontextmanager
async def lifespan(app: FastAPI):
    get_settings()  # falla pronto si falta una variable de entorno
    db = app.dependency_overrides.get(get_db, get_db)()
    ensure_indexes(db)
    CountryService(db).seed_if_empty()
    consumer = None
    if broker_enabled():
        logging.getLogger(__name__).info("Eventos: modo RabbitMQ (CloudAMQP) con consumidor en segundo plano")
        consumer = EventConsumer(db)
        consumer.start()
    else:
        logging.getLogger(__name__).info("Eventos: modo en línea (sin CLOUDAMQP_URL)")
    yield
    if consumer:
        consumer.stop()


app = FastAPI(
    title="Atlas Rush API",
    version="1.0.0",
    description=DESCRIPTION,
    openapi_tags=TAGS,
    lifespan=lifespan,
)
register_error_handlers(app)
for router in (auth_router, players_router, countries_router, scores_router, ranking_router, daily_router, events_router):
    app.include_router(router)


class Health(BaseModel):
    status: str
    time: datetime


@app.get(
    "/health",
    tags=["Sistema"],
    response_model=Health,
    summary="Estado del servidor",
    description="Responde si la API está viva. La app lo usa para despertar el servidor de Render.",
)
def health():
    return Health(status="ok", time=datetime.now(timezone.utc))


@app.get("/", include_in_schema=False)
def root():
    return RedirectResponse("/docs")
