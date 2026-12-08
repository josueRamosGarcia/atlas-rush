from fastapi import APIRouter, Depends
from pymongo.database import Database

from app.auth.entity import AuthResponse, LoginRequest, RegisterRequest
from app.auth.service import AuthService
from app.core.database import get_db
from app.core.errors import error_responses

router = APIRouter(prefix="/auth", tags=["Autenticación"])


@router.post(
    "/register",
    response_model=AuthResponse,
    status_code=201,
    summary="Crear cuenta",
    description="Crea un jugador (el usuario se guarda en minúsculas) y devuelve su token.",
    responses=error_responses(409, 422),
)
def register(request: RegisterRequest, db: Database = Depends(get_db)):
    return AuthService(db).register(request)


@router.post(
    "/login",
    response_model=AuthResponse,
    summary="Iniciar sesión",
    description="Valida usuario y contraseña y devuelve un token JWT.",
    responses=error_responses(401, 422),
)
def login(request: LoginRequest, db: Database = Depends(get_db)):
    return AuthService(db).login(request)
