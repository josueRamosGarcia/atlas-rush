"""Reto diario: generación determinista por fecha y calificación en el servidor."""

import random
from datetime import datetime, timezone

from fastapi import HTTPException
from pymongo.database import Database
from pymongo.errors import DuplicateKeyError

from app.countries.repository import CountryRepository
from app.daily.entity import DailyChallenge, DailyQuestion, DailySubmitRequest, DailySubmitResponse
from app.daily.repository import DailyRepository
from app.events.publisher import publish
from app.players.repository import PlayerRepository
from app.ranking.service import RankingService
from app.scores.entity import QuestionType
from app.scores.service import points_for

QUESTIONS = 10
SECONDS = 12


def today_utc() -> str:
    return datetime.now(timezone.utc).date().isoformat()


def generate_questions(date: str, countries: list[dict]) -> list[DailyQuestion]:
    """Misma fecha y mismos países => mismas preguntas."""
    rng = random.Random(date)
    ordered = sorted(countries, key=lambda c: c["code"])
    questions = []
    for i, country in enumerate(rng.sample(ordered, QUESTIONS)):
        question_type = rng.choice(list(QuestionType))
        others = [c for c in ordered if c["code"] != country["code"]]
        same_region = [c for c in others if c["region"] == country["region"]]
        distractors = rng.sample(same_region, min(3, len(same_region)))
        if len(distractors) < 3:
            rest = [c for c in others if c["region"] != country["region"]]
            distractors += rng.sample(rest, 3 - len(distractors))
        options = [country["code"], *(c["code"] for c in distractors)]
        rng.shuffle(options)
        questions.append(
            DailyQuestion(id=f"{date}-{i}", type=question_type, country_code=country["code"], options=options)
        )
    return questions


def grade(questions: list[DailyQuestion], answers: dict) -> tuple[list[dict], int, int, int]:
    """Califica en el orden de las preguntas. Devuelve (detalle, aciertos, puntos, mejor combo)."""
    detail, correct, points, streak, best = [], 0, 0, 0, 0
    for question in questions:
        answer = answers.get(question.id)
        is_correct = answer is not None and answer.answer_code == question.country_code
        seconds = max(0, min(SECONDS, answer.time_left_sec)) if answer else 0
        gained = 0
        if is_correct:
            gained = points_for(seconds, streak)
            correct += 1
            streak += 1
            best = max(best, streak)
        else:
            streak = 0
        points += gained
        detail.append(
            {
                "question_id": question.id,
                "answer_code": answer.answer_code if answer else None,
                "time_left_sec": seconds,
                "correct": is_correct,
                "points": gained,
            }
        )
    return detail, correct, points, best


class DailyService:
    def __init__(self, db: Database):
        self.results = DailyRepository(db)
        self.countries = CountryRepository(db)
        self.players = PlayerRepository(db)
        self.ranking = RankingService(db)
        self.db = db

    def challenge(self, player: dict) -> DailyChallenge:
        date = today_utc()
        return DailyChallenge(
            date=date,
            seconds_per_question=SECONDS,
            already_played=self.results.has_played(str(player["_id"]), date),
            questions=generate_questions(date, self.countries.find_all()),
        )

    def submit(self, player: dict, request: DailySubmitRequest) -> DailySubmitResponse:
        date = today_utc()
        player_id = str(player["_id"])
        if self.results.has_played(player_id, date):
            raise HTTPException(409, "Ya jugaste el reto de hoy")

        questions = generate_questions(date, self.countries.find_all())
        answers = {answer.question_id: answer for answer in request.answers}
        if len(answers) != len(request.answers):
            raise HTTPException(400, "Hay preguntas repetidas")
        if not answers.keys() <= {question.id for question in questions}:
            raise HTTPException(400, "Las respuestas no corresponden al reto de hoy")

        detail, correct, points, best_combo = grade(questions, answers)
        try:
            result = self.results.insert(
                {
                    "player_id": player_id,
                    "username": player["username"],
                    "date": date,
                    "points": points,
                    "correct": correct,
                    "answers": detail,
                    "created_at": datetime.now(timezone.utc),
                }
            )
        except DuplicateKeyError:
            raise HTTPException(409, "Ya jugaste el reto de hoy")

        updated = self.players.add_game(player["_id"], points, correct, QUESTIONS, best_combo)
        publish(
            self.db,
            {
                "type": "daily.submitted",
                "player_id": player_id,
                "username": player["username"],
                "correct": correct,
                "points": points,
                "total_points": updated["total_points"],
            },
        )
        return DailySubmitResponse(correct=correct, points=points, position=self.ranking.daily_position(result))
