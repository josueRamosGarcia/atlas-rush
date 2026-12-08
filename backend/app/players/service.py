from app.players.entity import PlayerProfile

TITLES = [
    (100_000, "Maestro del Atlas"),
    (50_000, "Embajador"),
    (20_000, "Cartógrafo"),
    (5_000, "Explorador"),
    (0, "Turista"),
]


def title_for(total_points: int) -> str:
    return next(title for minimum, title in TITLES if total_points >= minimum)


def to_profile(player: dict) -> PlayerProfile:
    total = player["total_answers"]
    data = {key: value for key, value in player.items() if key in PlayerProfile.model_fields}
    return PlayerProfile(
        **data,
        id=str(player["_id"]),
        title=title_for(player["total_points"]),
        accuracy=round(100 * player["correct_answers"] / total, 1) if total else 0.0,
    )
