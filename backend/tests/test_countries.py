def test_seed_and_queries(client):
    countries = client.get("/countries").json()
    assert len(countries) >= 190
    assert all(country["capital"] for country in countries)

    oceania = client.get("/countries", params={"region": "Oceania"}).json()
    assert oceania and {c["region"] for c in oceania} == {"Oceania"}

    assert client.get("/countries/mx").json()["name_es"] == "México"
    assert client.get("/countries/ZZ").status_code == 404
