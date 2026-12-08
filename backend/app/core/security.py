"""Contraseñas (bcrypt), tokens JWT y dependencias de autenticación."""

from datetime import datetime, timedelta, timezone

import bcrypt
import jwt
from fastapi import Depends, HTTPException
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from pymongo.database import Database

from app.core.config import get_settings
from app.core.database import get_db
from app.players.repository import PlayerRepository

ALGORITHM = "HS256"
bearer = HTTPBearer(auto_error=False, description="Pega el access_token de /auth/login")


def hash_password(password: str) -> str:
    return bcrypt.hashpw(password.encode(), bcrypt.gensalt()).decode()


def verify_password(password: str, password_hash: str) -> bool:
    encoded = password.encode()
    # bcrypt solo admite 72 bytes; una más larga no pudo registrarse.
    return len(encoded) <= 72 and bcrypt.checkpw(encoded, password_hash.encode())


def create_token(player_id: str) -> str:
    settings = get_settings()
    expires = datetime.now(timezone.utc) + timedelta(days=settings.jwt_expire_days)
    return jwt.encode({"sub": player_id, "exp": expires}, settings.jwt_secret, algorithm=ALGORITHM)


def _unauthorized(detail: str) -> HTTPException:
    return HTTPException(401, detail, headers={"WWW-Authenticate": "Bearer"})


def get_optional_player(
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer),
    db: Database = Depends(get_db),
) -> dict | None:
    """Jugador del token, o None si no se envió token. Un token malo da 401."""
    if credentials is None:
        return None
    try:
        payload = jwt.decode(
            credentials.credentials,
            get_settings().jwt_secret,
            algorithms=[ALGORITHM],
            options={"require": ["sub", "exp"]},
        )
    except jwt.InvalidTokenError:
        raise _unauthorized("Token inválido o expirado")
    player = PlayerRepository(db).find_by_id(payload["sub"])
    if player is None:
        raise _unauthorized("La cuenta ya no existe")
    return player


def get_current_player(player: dict | None = Depends(get_optional_player)) -> dict:
    if player is None:
        raise _unauthorized("Necesitas iniciar sesión")
    return player
