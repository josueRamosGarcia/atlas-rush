from fastapi import HTTPException
from pymongo.database import Database
from pymongo.errors import DuplicateKeyError

from app.auth.entity import AuthResponse, LoginRequest, RegisterRequest
from app.core.security import create_token, hash_password, verify_password
from app.players.repository import PlayerRepository
from app.players.service import to_profile


class AuthService:
    def __init__(self, db: Database):
        self.players = PlayerRepository(db)

    def register(self, request: RegisterRequest) -> AuthResponse:
        try:
            player = self.players.create(request.username.lower(), hash_password(request.password))
        except DuplicateKeyError:
            raise HTTPException(409, "Ese nombre de usuario ya existe")
        return self._session(player)

    def login(self, request: LoginRequest) -> AuthResponse:
        player = self.players.find_by_username(request.username.lower())
        if player is None or not verify_password(request.password, player["password_hash"]):
            raise HTTPException(401, "Usuario o contraseña incorrectos")
        return self._session(player)

    def _session(self, player: dict) -> AuthResponse:
        return AuthResponse(access_token=create_token(str(player["_id"])), player=to_profile(player))
