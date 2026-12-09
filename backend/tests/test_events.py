from unittest.mock import MagicMock, patch

from app.core.database import ensure_indexes
from app.events.publisher import publish
from app.events.service import EventService, earned_codes


def score_body(**changes):
    body = {
        "mode": "FLAG_TO_COUNTRY", "level": 2, "correct": 10, "total": 10,
        "points": 3000, "max_combo": 10, "game_over": False, "duration_sec": 60,
    }
    return {**body, **changes}


def test_codigos_de_logros():
    base = {"type": "score.submitted", "stars": 1, "max_combo": 2, "level": 1, "total_points": 100}
    assert earned_codes(base) == ["FIRST_GAME"]
    full = {**base, "stars": 3, "max_combo": 10, "level": 6, "total_points": 1000}
    assert set(earned_codes(full)) == {"FIRST_GAME", "PERFECT_LEVEL", "COMBO_10", "WORLD_EXPLORER", "POINTS_1000"}
    assert earned_codes({"type": "daily.submitted", "total_points": 5}) == ["DAILY_DONE"]
    assert earned_codes({"type": "otro"}) == []


def test_logros_son_idempotentes(db):
    event = {"type": "score.submitted", "player_id": "p1", "username": "ana_23", "stars": 3,
             "max_combo": 3, "level": 2, "total_points": 10}
    ensure_indexes(db)
    service = EventService(db)
    assert set(service.handle(event)) == {"FIRST_GAME", "PERFECT_LEVEL"}
    assert service.handle(event) == []  # el mismo evento otra vez no duplica logros
    assert db.achievements.count_documents({"player_id": "p1"}) == 2


def test_evento_sin_jugador_se_ignora(db):
    assert EventService(db).handle({"type": "score.submitted"}) == []


def test_actividad_menciona_region(db):
    EventService(db).handle({"type": "score.submitted", "player_id": "p1", "username": "ana_23",
                             "stars": 3, "level": 2, "max_combo": 1, "total_points": 1})
    messages = [a.message for a in EventService(db).activity()]
    assert "ana_23 consiguió 3★ en Europa" in messages


def test_guardar_puntaje_da_logros_en_linea(client, register):
    headers = register()
    assert client.post("/scores", json=score_body(), headers=headers).status_code == 201
    response = client.get("/players/me/achievements", headers=headers)
    codes = {a["code"] for a in response.json()}
    assert codes == {"FIRST_GAME", "PERFECT_LEVEL", "COMBO_10", "POINTS_1000"}
    activity = client.get("/events/activity").json()
    assert len(activity) >= 4 and "message_en" in activity[0]


def test_logros_requieren_token(client):
    assert client.get("/players/me/achievements").status_code == 401


def test_reto_diario_da_logro(client, register):
    headers = register()
    questions = client.get("/daily", headers=headers).json()["questions"]
    answers = [{"question_id": q["id"], "answer_code": q["country_code"], "time_left_sec": 5} for q in questions]
    assert client.post("/daily/submit", json={"answers": answers}, headers=headers).status_code == 201
    codes = {a["code"] for a in client.get("/players/me/achievements", headers=headers).json()}
    assert "DAILY_DONE" in codes


def test_con_broker_publica_en_la_cola(db):
    settings = MagicMock(cloudamqp_url="amqps://fake")
    with patch("app.events.publisher.get_settings", return_value=settings), \
         patch("app.events.publisher.pika.BlockingConnection") as connection:
        publish(db, {"type": "score.submitted", "player_id": "p1", "username": "ana_23"})
    channel = connection.return_value.channel.return_value
    channel.basic_publish.assert_called_once()
    assert db.achievements.count_documents({}) == 0  # lo procesará el consumidor, no la petición


def test_si_el_broker_falla_se_procesa_en_linea(db):
    settings = MagicMock(cloudamqp_url="amqps://fake")
    with patch("app.events.publisher.get_settings", return_value=settings), \
         patch("app.events.publisher.pika.BlockingConnection", side_effect=OSError("sin red")):
        publish(db, {"type": "daily.submitted", "player_id": "p1", "username": "ana_23", "total_points": 5})
    assert db.achievements.count_documents({"code": "DAILY_DONE"}) == 1
