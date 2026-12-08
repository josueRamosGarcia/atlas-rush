from pydantic import BaseModel, ConfigDict, Field, field_validator

from app.players.entity import PlayerProfile

_EXAMPLE = {"examples": [{"username": "ana_23", "password": "secreto123"}]}


class RegisterRequest(BaseModel):
    model_config = ConfigDict(json_schema_extra=_EXAMPLE)

    username: str = Field(pattern=r"^[a-zA-Z0-9_]{3,20}$", description="3 a 20 letras, números o _")
    password: str = Field(min_length=6, description="Mínimo 6 caracteres")

    @field_validator("password")
    @classmethod
    def password_fits_bcrypt(cls, value: str) -> str:
        if len(value.encode()) > 72:
            raise ValueError("la contraseña es demasiado larga (máximo 72 bytes)")
        return value


class LoginRequest(BaseModel):
    model_config = ConfigDict(json_schema_extra=_EXAMPLE)

    username: str
    password: str


class AuthResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"
    player: PlayerProfile
