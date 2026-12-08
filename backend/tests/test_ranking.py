from tests.test_scores import game


def test_global_and_level_ranking(client, register):
    ana, beto, caro = register("ana"), register("beto"), register("caro")
    client.post("/scores", json=game(points=1000), headers=ana)
    client.post("/scores", json=game(points=3000), headers=beto)
    client.post("/scores", json=game(points=2500), headers=ana)

    ranking = client.get("/ranking/global", headers=ana).json()
    assert [e["username"] for e in ranking["entries"]] == ["ana", "beto", "caro"]
    assert ranking["me"] == {"position": 1, "points": 3500}
    assert client.get("/ranking/global").json()["me"] is None

    params = {"mode": "FLAG_TO_COUNTRY", "level": 1}
    level = client.get("/ranking/level", params=params, headers=ana).json()
    assert [(e["username"], e["points"]) for e in level["entries"]] == [("beto", 3000), ("ana", 2500)]
    assert level["me"] == {"position": 2, "points": 2500}
    assert client.get("/ranking/level", params=params, headers=caro).json()["me"] is None
