from pymongo.database import Database


class CountryRepository:
    def __init__(self, db: Database):
        self.collection = db.countries

    def is_empty(self) -> bool:
        return self.collection.count_documents({}, limit=1) == 0

    def insert_many(self, countries: list[dict]) -> None:
        self.collection.insert_many([{"_id": c["code"], **c} for c in countries])

    def find_all(self, region: str | None = None) -> list[dict]:
        query = {"region": region} if region else {}
        return list(self.collection.find(query).sort("_id", 1))

    def find_by_code(self, code: str) -> dict | None:
        return self.collection.find_one({"_id": code})
