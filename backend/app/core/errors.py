"""Formato de error uniforme: {"detail": "mensaje"}."""

import logging

from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from pydantic import BaseModel
from pymongo.errors import PyMongoError

logger = logging.getLogger(__name__)


class ErrorResponse(BaseModel):
    detail: str


def error_responses(*codes: int) -> dict:
    """Documenta en Swagger los errores que puede devolver un endpoint."""
    descriptions = {
        400: "Petición inválida",
        401: "Falta el token o las credenciales no son válidas",
        404: "No encontrado",
        409: "Conflicto con un dato existente",
        422: "Datos con formato incorrecto",
    }
    return {code: {"model": ErrorResponse, "description": descriptions[code]} for code in codes}


def register_error_handlers(app: FastAPI) -> None:
    @app.exception_handler(RequestValidationError)
    def validation_error(_: Request, exc: RequestValidationError) -> JSONResponse:
        messages = []
        for error in exc.errors():
            field = ".".join(str(part) for part in error["loc"] if part != "body")
            messages.append(f"{field}: {error['msg']}" if field else error["msg"])
        return JSONResponse(status_code=422, content={"detail": "; ".join(messages)})

    @app.exception_handler(PyMongoError)
    def database_error(_: Request, exc: PyMongoError) -> JSONResponse:
        # Solo el tipo: el mensaje de pymongo puede incluir datos de la conexión.
        logger.error("Error de base de datos: %s", type(exc).__name__)
        return JSONResponse(status_code=503, content={"detail": "La base de datos no está disponible"})
