"""Genera app/countries/data/countries.json a partir del dataset mledoze/countries.

Las capitales en español salen de scripts/capitals_es.json (etiquetas de Wikidata
revisadas a mano), porque el dataset solo las trae en inglés.

Uso (desde backend/):  python scripts/build_countries_seed.py
"""

import json
import urllib.request
from pathlib import Path

SOURCE_URL = "https://raw.githubusercontent.com/mledoze/countries/master/countries.json"
CAPITALS_ES = json.loads((Path(__file__).resolve().parent / "capitals_es.json").read_text(encoding="utf-8"))
OUTPUT = Path(__file__).resolve().parent.parent / "app" / "countries" / "data" / "countries.json"


def to_country(raw: dict) -> dict | None:
    """Convierte un país del dataset; devuelve None si no se debe incluir."""
    capitals = [c for c in raw.get("capital", []) if c]
    if not raw.get("unMember") or not capitals:
        return None
    lat, lng = raw["latlng"]
    return {
        "code": raw["cca2"],
        "name_en": raw["name"]["common"],
        "name_es": raw["translations"]["spa"]["common"],
        "capital": capitals[0],
        "capital_es": CAPITALS_ES.get(raw["cca2"], capitals[0]),
        "region": raw["region"],
        "subregion": raw.get("subregion", ""),
        "lat": float(lat),
        "lng": float(lng),
        "area": float(raw.get("area", 0)),
        "flag_emoji": raw.get("flag", ""),
    }


def main() -> None:
    with urllib.request.urlopen(SOURCE_URL, timeout=60) as response:
        dataset = json.load(response)

    countries = sorted(filter(None, map(to_country, dataset)), key=lambda c: c["code"])
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(json.dumps(countries, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    regions: dict[str, int] = {}
    for country in countries:
        regions[country["region"]] = regions.get(country["region"], 0) + 1
    print(f"{len(countries)} países guardados en {OUTPUT}")
    print(regions)


if __name__ == "__main__":
    main()
