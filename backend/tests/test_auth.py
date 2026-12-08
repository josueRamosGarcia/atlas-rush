def test_register_and_login(client, db):
    body = {"username": "Ana_23", "password": "secreto123"}
    created = client.post("/auth/register", json=body)
    assert created.status_code == 201
    assert created.json()["player"]["username"] == "ana_23"
    assert created.json()["player"]["title"] == "Turista"
    assert db.players.find_one()["password_hash"] != body["password"]

    login = client.post("/auth/login", json={"username": "ANA_23", "password": "secreto123"})
    assert login.status_code == 200
    headers = {"Authorization": f"Bearer {login.json()['access_token']}"}
    assert client.get("/players/me", headers=headers).json()["username"] == "ana_23"


def test_duplicate_username(client, register):
    register("ana_23")
    response = client.post("/auth/register", json={"username": "ANA_23", "password": "otraclave"})
    assert response.status_code == 409
    assert isinstance(response.json()["detail"], str)


def test_bad_password(client, register):
    register()
    for password in ("equivocada", "x" * 100):
        response = client.post("/auth/login", json={"username": "ana_23", "password": password})
        assert response.status_code == 401


def test_register_validation(client):
    for body in (
        {"username": "ab", "password": "secreto123"},
        {"username": "con espacio", "password": "secreto123"},
        {"username": "valido", "password": "123"},
        {"username": "valido", "password": "ñ" * 40},
    ):
        response = client.post("/auth/register", json=body)
        assert response.status_code == 422, body
        assert isinstance(response.json()["detail"], str)


def test_protected_endpoint_needs_valid_token(client):
    assert client.get("/players/me").status_code == 401
    assert client.get("/players/me", headers={"Authorization": "Bearer basura"}).status_code == 401
