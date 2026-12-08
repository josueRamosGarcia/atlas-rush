import json
import logging
from pathlib import Path

from fastapi import HTTPException
from pymongo.database import Database

from app.countries.repository import CountryRepository

SEED_FILE = Path(__file__).parent / "data" / "countries.json"
logger = logging.getLogger(__name__)


class CountryService:
    def __init__(self, db: Database):
        self.repository = CountryRepository(db)

    def seed_if_empty(self) -> None:
        if not self.repository.is_empty():
            return
        countries = json.loads(SEED_FILE.read_text(encoding="utf-8"))
        self.repository.insert_many(countries)
        logger.info("Semilla cargada: %d países", len(countries))

    def find_all(self, region: str | None = None) -> list[dict]:
        return self.repository.find_all(region)

    def get(self, code: str) -> dict:
        country = self.repository.find_by_code(code.upper())
        if country is None:
            raise HTTPException(404, "País no encontrado")
        return country
