from enum import Enum

from pydantic import BaseModel, ConfigDict


class Region(str, Enum):
    AMERICAS = "Americas"
    EUROPE = "Europe"
    ASIA = "Asia"
    AFRICA = "Africa"
    OCEANIA = "Oceania"


class Country(BaseModel):
    model_config = ConfigDict(
        json_schema_extra={
            "examples": [
                {
                    "code": "MX",
                    "name_en": "Mexico",
                    "name_es": "México",
                    "capital": "Mexico City",
                    "capital_es": "Ciudad de México",
                    "region": "Americas",
                    "subregion": "North America",
                    "lat": 23.0,
                    "lng": -102.0,
                    "area": 1964375.0,
                    "flag_emoji": "🇲🇽",
                }
            ]
        }
    )

    code: str
    name_en: str
    name_es: str
    capital: str
    capital_es: str
    region: Region
    subregion: str
    lat: float
    lng: float
    area: float
    flag_emoji: str
