def test_seed_and_queries(client):
    countries = client.get("/countries").json()
    assert len(countries) >= 190
    assert all(country["capital"] for country in countries)
    assert all(country["capital_es"] for country in countries)

    oceania = client.get("/countries", params={"region": "Oceania"}).json()
    assert oceania and {c["region"] for c in oceania} == {"Oceania"}

    mexico = client.get("/countries/mx").json()
    assert mexico["name_es"] == "México"
    assert mexico["capital"] == "Mexico City"
    assert mexico["capital_es"] == "Ciudad de México"
    assert client.get("/countries/ZZ").status_code == 404


def test_sync_seed_updates_existing_countries(db):
    """Una base que ya tenía países (sin capital_es) se completa al arrancar."""
    from app.countries.service import CountryService

    db.countries.delete_many({})
    db.countries.insert_one({"_id": "MX", "code": "MX", "capital": "Mexico City"})
    CountryService(db).sync_seed()

    assert db.countries.find_one({"_id": "MX"})["capital_es"] == "Ciudad de México"
    assert db.countries.count_documents({}) >= 190
