from pydantic import BaseModel, ConfigDict, Field

from app.scores.entity import QuestionType


class DailyQuestion(BaseModel):
    id: str
    type: QuestionType
    country_code: str = Field(description="País preguntado (respuesta correcta)")
    options: list[str] = Field(description="4 códigos de país")


class DailyChallenge(BaseModel):
    model_config = ConfigDict(
        json_schema_extra={
            "examples": [
                {
                    "date": "2026-12-07",
                    "seconds_per_question": 12,
                    "already_played": False,
                    "questions": [
                        {
                            "id": "2026-12-07-0",
                            "type": "FLAG_TO_COUNTRY",
                            "country_code": "MX",
                            "options": ["BR", "MX", "PE", "CA"],
                        }
                    ],
                }
            ]
        }
    )

    date: str
    seconds_per_question: int
    already_played: bool
    questions: list[DailyQuestion]


class DailyAnswer(BaseModel):
    question_id: str
    answer_code: str | None = Field(None, description="null si se acabó el tiempo")
    time_left_sec: int = Field(description="Se ajusta al rango 0..12")


class DailySubmitRequest(BaseModel):
    model_config = ConfigDict(
        json_schema_extra={
            "examples": [
                {"answers": [{"question_id": "2026-12-07-0", "answer_code": "MX", "time_left_sec": 9}]}
            ]
        }
    )

    answers: list[DailyAnswer] = Field(min_length=1, max_length=10)


class DailySubmitResponse(BaseModel):
    model_config = ConfigDict(json_schema_extra={"examples": [{"correct": 8, "points": 3040, "position": 3}]})

    correct: int
    points: int
    position: int
