import json
import secrets
from datetime import date, datetime, timedelta
from decimal import Decimal
from zoneinfo import ZoneInfo

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.api.dependencies import require_roles
from app.api.schemas import BarberGameFinishInput
from app.application.common import require_record
from app.infrastructure.database import get_db, utc_now
from app.infrastructure.models import BarberGameRound, BarberSlotSpin, Client, GameReward, User


router = APIRouter(tags=["Games"])
client_user = require_roles("client")

GAME_DURATION_MS = 18_000
GAME_DEADLINE_SECONDS = 120
MIN_FINISH_ELAPSED_MS = GAME_DURATION_MS - 1_500
TARGET_SCORE = 8
REWARD_AMOUNT = Decimal("2000")
REWARD_VALIDITY_DAYS = 7
SLOT_SPINS_PER_DAY = 3
SLOT_REWARD_AMOUNTS = {
    3: Decimal("2000"),
    4: Decimal("4000"),
    5: Decimal("8000"),
}
SLOT_SYMBOLS = (
    "scissors",
    "comb",
    "clippers",
    "razor",
    "brush",
    "barber_pole",
    "soap",
    "mustache",
)

TOOLS = (
    ("tijeras", "✂️"),
    ("peine", "🪮"),
    ("máquina", "💈"),
    ("navaja", "🪒"),
    ("pomada", "🧴"),
)


def _client_id(db: Session, user: User) -> int:
    client = require_record(db.get(Client, user.user_id), "Client profile not found.")
    return client.client_id


def _new_challenge() -> list[dict]:
    randomizer = secrets.SystemRandom()
    items = [("herramienta", randomizer.choice(TOOLS)) for _ in range(12)]
    items.extend(("espuma", ("burbuja", "🫧")) for _ in range(5))
    randomizer.shuffle(items)
    return [
        {
            "object_id": secrets.token_hex(12),
            "kind": kind,
            "item": item[0],
            "icon": item[1],
            "spawn_ms": index * 850,
            "duration_ms": 1_900,
            "x": randomizer.randint(12, 88) / 100,
        }
        for index, (kind, item) in enumerate(items)
    ]


def _new_slot_grid() -> list[list[str]]:
    randomizer = secrets.SystemRandom()
    symbols = [randomizer.choice(SLOT_SYMBOLS) for _ in range(15)]
    return [symbols[index:index + 5] for index in range(0, 15, 5)]


def _slot_reward_amount(grid: list[list[str]]) -> Decimal | None:
    best_run = 0
    for row in grid:
        run = 0
        previous = None
        for symbol in row:
            run = run + 1 if symbol == previous else 1
            previous = symbol
            best_run = max(best_run, run)
    return SLOT_REWARD_AMOUNTS.get(best_run)


def _reward_payload(reward: GameReward) -> dict:
    return {
        "reward_id": reward.id,
        "amount": float(reward.amount),
        "expires_at": reward.expires_at.isoformat(),
    }


def _available_rewards(db: Session, client_id: int, now) -> list[dict]:
    rewards = db.scalars(select(GameReward).where(
        GameReward.client_id == client_id,
        GameReward.appointment_id.is_(None),
        GameReward.redeemed_at.is_(None),
        GameReward.expires_at > now,
    ).order_by(GameReward.expires_at, GameReward.id)).all()
    return [_reward_payload(reward) for reward in rewards]


def _round_payload(game_round: BarberGameRound, now) -> dict:
    elapsed_ms = max(0, int((now - game_round.started_at).total_seconds() * 1000))
    return {
        "round_id": game_round.id,
        "duration_ms": GAME_DURATION_MS,
        "target_score": TARGET_SCORE,
        "elapsed_ms": min(elapsed_ms, GAME_DURATION_MS),
        "objects": json.loads(game_round.objects_json),
    }


def _result_payload(db: Session, game_round: BarberGameRound) -> dict:
    reward = db.get(GameReward, game_round.reward_id) if game_round.reward_id else None
    return {
        "score": game_round.score or 0,
        "target_score": TARGET_SCORE,
        "won": bool(game_round.won),
        "reward": _reward_payload(reward) if reward else None,
    }


def _slot_spin_payload(db: Session, spin: BarberSlotSpin, now) -> dict:
    reward = db.get(GameReward, spin.reward_id) if spin.reward_id else None
    return {
        "spin_id": spin.id,
        "spin_number": spin.spin_number,
        "symbols": json.loads(spin.symbols_json),
        "spins_remaining": SLOT_SPINS_PER_DAY - spin.spin_number,
        "reward": _reward_payload(reward) if reward else None,
        "rewards": _available_rewards(db, spin.client_id, now),
    }


@router.get("/games/barber-slice/status")
def barber_slice_status(
    db: Session = Depends(get_db), user: User = Depends(client_user)
):
    client_id = _client_id(db, user)
    now = utc_now()
    game_round = db.scalar(select(BarberGameRound).where(
        BarberGameRound.client_id == client_id,
        BarberGameRound.play_date == date.today(),
    ))
    round_state = None
    active_round = None
    if game_round:
        if game_round.completed_at:
            round_state = "completed"
        elif now > game_round.expires_at:
            round_state = "expired"
        else:
            round_state = "in_progress"
            active_round = _round_payload(game_round, now)
    return {
        "played_today": game_round is not None,
        "round_state": round_state,
        "score": game_round.score if game_round else None,
        "won": game_round.won if game_round else None,
        "target_score": TARGET_SCORE,
        "reward_amount": float(REWARD_AMOUNT),
        "active_round": active_round,
        "rewards": _available_rewards(db, client_id, now),
    }


@router.get("/game-rewards")
def client_game_rewards(
    db: Session = Depends(get_db), user: User = Depends(client_user)
):
    return _available_rewards(db, _client_id(db, user), utc_now())


@router.post("/games/barber-slice/rounds", status_code=status.HTTP_201_CREATED)
def start_barber_slice_round(
    db: Session = Depends(get_db), user: User = Depends(client_user)
):
    client_id = _client_id(db, user)
    today = date.today()
    existing = db.scalar(select(BarberGameRound).where(
        BarberGameRound.client_id == client_id,
        BarberGameRound.play_date == today,
    ))
    if existing:
        raise HTTPException(status.HTTP_409_CONFLICT, "You have already played today.")

    now = utc_now()
    game_round = BarberGameRound(
        client_id=client_id,
        play_date=today,
        objects_json=json.dumps(_new_challenge(), ensure_ascii=False),
        started_at=now,
        expires_at=now + timedelta(seconds=GAME_DEADLINE_SECONDS),
    )
    db.add(game_round)
    try:
        db.commit()
    except IntegrityError as exc:
        db.rollback()
        raise HTTPException(status.HTTP_409_CONFLICT, "You have already played today.") from exc
    db.refresh(game_round)
    return _round_payload(game_round, now)


@router.post("/games/barber-slice/rounds/{round_id}/finish")
def finish_barber_slice_round(
    round_id: int,
    payload: BarberGameFinishInput,
    db: Session = Depends(get_db),
    user: User = Depends(client_user),
):
    client_id = _client_id(db, user)
    game_round = db.scalar(select(BarberGameRound).where(
        BarberGameRound.id == round_id,
        BarberGameRound.client_id == client_id,
    ))
    game_round = require_record(game_round, "Game round not found.")
    if game_round.completed_at:
        return _result_payload(db, game_round)

    now = utc_now()
    if now > game_round.expires_at:
        game_round.completed_at = now
        game_round.score = 0
        game_round.won = False
        db.commit()
        return _result_payload(db, game_round)

    elapsed_ms = int((now - game_round.started_at).total_seconds() * 1000)
    if elapsed_ms < MIN_FINISH_ELAPSED_MS:
        raise HTTPException(status.HTTP_409_CONFLICT, "The game round is not complete yet.")

    hit_ids = [hit.object_id for hit in payload.hits]
    if len(set(hit_ids)) != len(hit_ids):
        raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, "Each game object can only be hit once.")
    objects = {item["object_id"]: item for item in json.loads(game_round.objects_json)}
    target_hits = 0
    hazard_hits = 0
    for hit in payload.hits:
        item = objects.get(hit.object_id)
        if item is None:
            raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, "The game result contains an unknown object.")
        if not item["spawn_ms"] <= hit.elapsed_ms <= item["spawn_ms"] + item["duration_ms"]:
            raise HTTPException(status.HTTP_422_UNPROCESSABLE_ENTITY, "The game result contains an out-of-time hit.")
        if item["kind"] == "herramienta":
            target_hits += 1
        else:
            hazard_hits += 1

    score = max(0, target_hits - hazard_hits * 2)
    won = score >= TARGET_SCORE
    game_round.completed_at = now
    game_round.score = score
    game_round.won = won
    if won:
        reward = GameReward(
            client_id=client_id,
            amount=REWARD_AMOUNT,
            expires_at=now + timedelta(days=REWARD_VALIDITY_DAYS),
        )
        db.add(reward)
        db.flush()
        game_round.reward_id = reward.id
    db.commit()
    return _result_payload(db, game_round)


@router.get("/games/barber-slots/status")
def barber_slots_status(
    db: Session = Depends(get_db), user: User = Depends(client_user)
):
    client_id = _client_id(db, user)
    now = utc_now()
    today = datetime.now(ZoneInfo("America/Bogota")).date()
    spins = db.scalars(select(BarberSlotSpin).where(
        BarberSlotSpin.client_id == client_id,
        BarberSlotSpin.play_date == today,
    ).order_by(BarberSlotSpin.spin_number)).all()
    spin_rows = []
    for spin in spins:
        reward = db.get(GameReward, spin.reward_id) if spin.reward_id else None
        spin_rows.append({
            "spin_id": spin.id,
            "spin_number": spin.spin_number,
            "symbols": json.loads(spin.symbols_json),
            "reward": _reward_payload(reward) if reward else None,
        })
    return {
        "spins_limit": SLOT_SPINS_PER_DAY,
        "spins_used": len(spins),
        "spins_remaining": max(0, SLOT_SPINS_PER_DAY - len(spins)),
        "spins": spin_rows,
        "rewards": _available_rewards(db, client_id, now),
    }


@router.post("/games/barber-slots/spin", status_code=status.HTTP_201_CREATED)
def spin_barber_slots(
    db: Session = Depends(get_db), user: User = Depends(client_user)
):
    client_id = _client_id(db, user)
    db.scalar(
        select(Client)
        .where(Client.client_id == client_id)
        .with_for_update()
    )
    today = datetime.now(ZoneInfo("America/Bogota")).date()
    spins = db.scalars(select(BarberSlotSpin).where(
        BarberSlotSpin.client_id == client_id,
        BarberSlotSpin.play_date == today,
    ).order_by(BarberSlotSpin.spin_number)).all()
    if len(spins) >= SLOT_SPINS_PER_DAY:
        raise HTTPException(
            status.HTTP_409_CONFLICT,
            "You have used all three spins for today.",
        )

    now = utc_now()
    grid = _new_slot_grid()
    reward_amount = _slot_reward_amount(grid)
    reward = None
    if reward_amount is not None:
        reward = GameReward(
            client_id=client_id,
            amount=reward_amount,
            expires_at=now + timedelta(days=REWARD_VALIDITY_DAYS),
        )
        db.add(reward)
        db.flush()

    spin = BarberSlotSpin(
        client_id=client_id,
        play_date=today,
        spin_number=len(spins) + 1,
        symbols_json=json.dumps(grid),
        reward_id=reward.id if reward else None,
    )
    db.add(spin)
    try:
        db.commit()
    except IntegrityError as exc:
        db.rollback()
        raise HTTPException(
            status.HTTP_409_CONFLICT,
            "A spin was already recorded. Refresh the game status.",
        ) from exc
    db.refresh(spin)
    return _slot_spin_payload(db, spin, now)
