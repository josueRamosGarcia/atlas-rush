from pymongo.database import Database


class CountryRepository:
    def __init__(self, db: Database):
        self.collection = db.countries

    def upsert_changed(self, countries: list[dict]) -> int:
        """Crea o reemplaza solo los países que no coinciden con la base. Devuelve cuántos cambió."""
        stored = {doc["_id"]: doc for doc in self.collection.find()}
        changed = 0
        for country in countries:
            document = {"_id": country["code"], **country}
            if stored.get(country["code"]) != document:
                self.collection.replace_one({"_id": country["code"]}, document, upsert=True)
                changed += 1
        return changed

    def find_all(self, region: str | None = None) -> list[dict]:
        query = {"region": region} if region else {}
        return list(self.collection.find(query).sort("_id", 1))

    def find_by_code(self, code: str) -> dict | None:
        return self.collection.find_one({"_id": code})
