from fastapi import APIRouter, Depends, Query
from pymongo.database import Database

from app.core.database import get_db
from app.core.errors import error_responses
from app.countries.entity import Country, Region
from app.countries.service import CountryService

router = APIRouter(prefix="/countries", tags=["Países"])


@router.get(
    "",
    response_model=list[Country],
    summary="Listar países",
    description="Todos los países ordenados por código. Se puede filtrar por región.",
    responses=error_responses(422),
)
def list_countries(
    region: Region | None = Query(None, description="Filtro por región"),
    db: Database = Depends(get_db),
):
    return CountryService(db).find_all(region.value if region else None)


@router.get(
    "/{code}",
    response_model=Country,
    summary="Consultar un país",
    description="Busca por código ISO de 2 letras (no distingue mayúsculas), p. ej. `MX`.",
    responses=error_responses(404),
)
def get_country(code: str, db: Database = Depends(get_db)):
    return CountryService(db).get(code)
