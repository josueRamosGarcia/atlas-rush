from app.daily.service import generate_questions


def perfect_answers(challenge, time_left=12):
    return {
        "answers": [
            {"question_id": q["id"], "answer_code": q["country_code"], "time_left_sec": time_left}
            for q in challenge["questions"]
        ]
    }


def test_daily_is_deterministic(client):
    countries = client.get("/countries").json()
    first = generate_questions("2026-12-07", countries)
    assert first == generate_questions("2026-12-07", list(reversed(countries)))
    assert first != generate_questions("2026-12-08", countries)

    region = {c["code"]: c["region"] for c in countries}
    assert len(first) == 10
    assert len({q.country_code for q in first}) == 10
    for question in first:
        assert len(set(question.options)) == 4
        assert question.country_code in question.options
        assert {region[code] for code in question.options} == {region[question.country_code]}


def test_submit_once_and_server_grades(client, register):
    headers = register()
    challenge = client.get("/daily", headers=headers).json()
    assert challenge["already_played"] is False

    # El tiempo enviado se limita a 12 s: 220 por acierto x (1,1,1,2,2,2,3,3,3,3)
    response = client.post("/daily/submit", json=perfect_answers(challenge, 999), headers=headers)
    assert response.status_code == 201, response.text
    assert response.json() == {"correct": 10, "points": 220 * 21, "position": 1}

    assert client.post("/daily/submit", json=perfect_answers(challenge), headers=headers).status_code == 409
    assert client.get("/daily", headers=headers).json()["already_played"] is True
    assert client.get("/players/me", headers=headers).json()["total_points"] == 220 * 21


def test_wrong_answer_resets_streak_and_ranking_is_sorted(client, register):
    ana, beto = register("ana"), register("beto")
    challenge = client.get("/daily", headers=ana).json()

    answers = perfect_answers(challenge, 0)
    answers["answers"][3]["answer_code"] = None
    result = client.post("/daily/submit", json=answers, headers=ana).json()
    # 3 aciertos (x1), fallo, 6 aciertos (x1 x1 x1 x2 x2 x2)
    assert (result["correct"], result["points"]) == (9, 1200)

    best = client.post("/daily/submit", json=perfect_answers(challenge), headers=beto).json()
    assert best["position"] == 1

    ranking = client.get("/ranking/daily", headers=ana).json()
    assert [e["username"] for e in ranking["entries"]] == ["beto", "ana"]
    assert ranking["me"]["position"] == 2
    assert client.get("/ranking/daily", params={"date": "2000-01-01"}).json()["entries"] == []


def test_rejects_foreign_or_repeated_questions(client, register):
    headers = register()
    old = {"question_id": "2000-01-01-0", "answer_code": "MX", "time_left_sec": 5}
    assert client.post("/daily/submit", json={"answers": [old]}, headers=headers).status_code == 400

    question = client.get("/daily", headers=headers).json()["questions"][0]
    answer = {"question_id": question["id"], "answer_code": "MX", "time_left_sec": 5}
    assert client.post("/daily/submit", json={"answers": [answer] * 2}, headers=headers).status_code == 400
