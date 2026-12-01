"""Add daily barber game rounds and redeemable rewards."""

from typing import Sequence, Union

import sqlalchemy as sa
from alembic import op


revision: str = "20261130_game_rewards"
down_revision: Union[str, Sequence[str], None] = "20261220_english_schema"
branch_labels: Union[str, Sequence[str], None] = None
depends_on: Union[str, Sequence[str], None] = None


def upgrade() -> None:
    op.create_table(
        "game_rewards",
        sa.Column("id", sa.Integer(), nullable=False),
        sa.Column("client_id", sa.Integer(), nullable=False),
        sa.Column("amount", sa.Numeric(10, 2), nullable=False),
        sa.Column("expires_at", sa.DateTime(), nullable=False),
        sa.Column("appointment_id", sa.Integer(), nullable=True),
        sa.Column("redeemed_at", sa.DateTime(), nullable=True),
        sa.Column("created_at", sa.DateTime(), nullable=False),
        sa.Column("updated_at", sa.DateTime(), nullable=False),
        sa.ForeignKeyConstraint(
            ["appointment_id"],
            ["appointments.appointment_id"],
            name="fk_game_rewards_appointment_id_appointments",
            ondelete="SET NULL",
        ),
        sa.ForeignKeyConstraint(
            ["client_id"],
            ["clients.client_id"],
            name="fk_game_rewards_client_id_clients",
            ondelete="CASCADE",
        ),
        sa.PrimaryKeyConstraint("id"),
        sa.UniqueConstraint("appointment_id", name="uq_game_rewards_appointment_id"),
    )
    op.create_index("ix_game_rewards_client_id", "game_rewards", ["client_id"], unique=False)

    op.create_table(
        "barber_game_rounds",
        sa.Column("id", sa.Integer(), nullable=False),
        sa.Column("client_id", sa.Integer(), nullable=False),
        sa.Column("play_date", sa.Date(), nullable=False),
        sa.Column("objects_json", sa.Text(), nullable=False),
        sa.Column("started_at", sa.DateTime(), nullable=False),
        sa.Column("expires_at", sa.DateTime(), nullable=False),
        sa.Column("completed_at", sa.DateTime(), nullable=True),
        sa.Column("score", sa.Integer(), nullable=True),
        sa.Column("won", sa.Boolean(), nullable=True),
        sa.Column("reward_id", sa.Integer(), nullable=True),
        sa.ForeignKeyConstraint(
            ["client_id"],
            ["clients.client_id"],
            name="fk_barber_game_rounds_client_id_clients",
            ondelete="CASCADE",
        ),
        sa.ForeignKeyConstraint(
            ["reward_id"],
            ["game_rewards.id"],
            name="fk_barber_game_rounds_reward_id_game_rewards",
            ondelete="SET NULL",
        ),
        sa.PrimaryKeyConstraint("id"),
        sa.UniqueConstraint("client_id", "play_date", name="uq_barber_game_rounds_client_date"),
        sa.UniqueConstraint("reward_id", name="uq_barber_game_rounds_reward_id"),
    )


def downgrade() -> None:
    op.drop_table("barber_game_rounds")
    op.drop_index("ix_game_rewards_client_id", table_name="game_rewards")
    op.drop_table("game_rewards")
