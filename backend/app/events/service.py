"""Procesa los eventos: otorga logros (idempotentes) y registra la actividad global."""

import logging

from pymongo.database import Database

from app.events.entity import ACHIEVEMENTS, Achievement, Activity
from app.events.repository import EventRepository

logger = logging.getLogger(__name__)

REGIONS = {
    1: ("América", "the Americas"),
    2: ("Europa", "Europe"),
    3: ("Asia", "Asia"),
    4: ("África", "Africa"),
    5: ("Oceanía", "Oceania"),
    6: ("el Mundo", "the World"),
}


def earned_codes(event: dict) -> list[str]:
    """Logros que merece este evento (algunos ya pueden estar desbloqueados)."""
    if event.get("type") == "daily.submitted":
        codes = ["DAILY_DONE"]
    elif event.get("type") == "score.submitted":
        codes = ["FIRST_GAME"]
        if event.get("stars", 0) >= 3:
            codes.append("PERFECT_LEVEL")
        if event.get("max_combo", 0) >= 10:
            codes.append("COMBO_10")
        if event.get("level") == 6 and event.get("stars", 0) >= 1:
            codes.append("WORLD_EXPLORER")
    else:
        return []
    if event.get("total_points", 0) >= 1000:
        codes.append("POINTS_1000")
    return codes


class EventService:
    def __init__(self, db: Database):
        self.repo = EventRepository(db)

    def handle(self, event: dict) -> list[str]:
        """Procesa un evento y devuelve los códigos de logros NUEVOS. Seguro de repetir."""
        player_id, username = event.get("player_id"), event.get("username")
        if not player_id or not username:
            logger.warning("Evento ignorado (sin jugador): %s", event.get("type"))
            return []

        new_codes = []
        for code in earned_codes(event):
            title, title_en = ACHIEVEMENTS[code]
            if self.repo.unlock(player_id, code, title, title_en):
                new_codes.append(code)
                self.repo.add_activity(
                    username, f"{username} desbloqueó «{title}»", f"{username} unlocked “{title_en}”"
                )

        if event.get("type") == "score.submitted" and event.get("stars", 0) >= 3:
            es, en = REGIONS.get(event.get("level"), ("el Mundo", "the World"))
            self.repo.add_activity(
                username, f"{username} consiguió 3★ en {es}", f"{username} got 3★ in {en}"
            )
        elif event.get("type") == "daily.submitted":
            self.repo.add_activity(
                username,
                f"{username} completó el reto diario con {event.get('points', 0)} puntos",
                f"{username} completed the daily challenge with {event.get('points', 0)} points",
            )
        logger.info("Evento %s procesado (logros nuevos: %s)", event.get("type"), new_codes)
        return new_codes

    def achievements(self, player_id: str) -> list[Achievement]:
        return [Achievement(**{k: d[k] for k in Achievement.model_fields}) for d in self.repo.achievements_of(player_id)]

    def activity(self, limit: int = 20) -> list[Activity]:
        return [Activity(**{k: d[k] for k in Activity.model_fields}) for d in self.repo.latest_activity(limit)]
