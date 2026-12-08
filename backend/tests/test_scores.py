import pytest

from app.players.service import title_for
from app.scores.service import points_for, stars_for


def game(**changes):
    body = {
        "mode": "FLAG_TO_COUNTRY",
        "level": 1,
        "correct": 10,
        "total": 10,
        "points": 3000,
        "max_combo": 10,
        "game_over": False,
        "duration_sec": 60,
    }
    body.update(changes)
    body["max_combo"] = changes.get("max_combo", min(body["max_combo"], max(body["correct"], 0)))
    return body


@pytest.mark.parametrize(
    "seconds, streak, expected",
    [(5, 0, 150), (5, 2, 150), (5, 3, 300), (5, 5, 300), (5, 6, 450), (15, 9, 750)],
)
def test_points_with_combos(seconds, streak, expected):
    assert points_for(seconds, streak) == expected


@pytest.mark.parametrize(
    "correct, total, game_over, expected",
    [(10, 10, False, 3), (9, 10, False, 2), (8, 10, False, 1), (4, 7, True, 0), (7, 10, False, 0), (0, 0, False, 0)],
)
def test_stars(correct, total, game_over, expected):
    assert stars_for(correct, total, game_over) == expected


def test_titles():
    points = (0, 4999, 5000, 20000, 50000, 100000)
    expected = ["Turista", "Turista", "Explorador", "Cartógrafo", "Embajador", "Maestro del Atlas"]
    assert [title_for(p) for p in points] == expected


def test_submit_updates_player(client, register):
    headers = register()
    first = client.post("/scores", json=game(), headers=headers)
    assert first.status_code == 201, first.text
    assert first.json()["stars"] == 3
    assert first.json()["new_total_points"] == 3000

    second = client.post("/scores", json=game(correct=8, points=2500, max_combo=5), headers=headers).json()
    assert second["stars"] == 1
    assert second["new_total_points"] == 5500
    assert second["title"] == "Explorador"

    me = client.get("/players/me", headers=headers).json()
    assert (me["games_played"], me["best_combo"], me["accuracy"]) == (2, 10, 90.0)
    assert [s["points"] for s in client.get("/scores/me", headers=headers).json()] == [2500, 3000]
    assert client.get("/players/me/progress", headers=headers).json() == {"FLAG_TO_COUNTRY": {"1": 3}}


@pytest.mark.parametrize(
    "changes",
    [
        {"mode": "OTRO"},
        {"level": 0},
        {"level": 7},
        {"correct": 11},
        {"total": 16},
        {"correct": -1},
        {"points": 7501},
        {"max_combo": 11},
    ],
)
def test_submit_validations(client, register, changes):
    response = client.post("/scores", json=game(**changes), headers=register())
    assert response.status_code == 422
    assert isinstance(response.json()["detail"], str)


def test_submit_requires_login(client):
    assert client.post("/scores", json=game()).status_code == 401
