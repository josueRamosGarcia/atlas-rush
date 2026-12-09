import os

# Antes de importar la app: valores de prueba (tienen prioridad sobre backend/.env).
os.environ["MONGODB_URI"] = "mongodb://localhost"
os.environ["MONGODB_DB"] = "atlasrush_test"
os.environ["JWT_SECRET"] = "secreto-solo-para-pruebas-con-32-bytes-o-mas"
os.environ["JWT_EXPIRE_DAYS"] = "30"
os.environ["CLOUDAMQP_URL"] = ""  # los tests nunca usan el broker real

import mongomock
import pytest
from fastapi.testclient import TestClient

from app.core.database import get_db
from app.main import app


@pytest.fixture
def db():
    return mongomock.MongoClient(tz_aware=True)["atlasrush_test"]


@pytest.fixture
def client(db):
    app.dependency_overrides[get_db] = lambda: db
    with TestClient(app) as test_client:
        yield test_client
    app.dependency_overrides.clear()


@pytest.fixture
def register(client):
    """Crea un jugador y devuelve sus cabeceras de autorización."""

    def _register(username="ana_23", password="secreto123"):
        response = client.post("/auth/register", json={"username": username, "password": password})
        assert response.status_code == 201, response.text
        return {"Authorization": f"Bearer {response.json()['access_token']}"}

    return _register
