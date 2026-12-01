"""Add daily barber slot-machine spins."""

from typing import Sequence, Union

import sqlalchemy as sa
from alembic import op


revision: str = "20261130_barber_slot_spins"
down_revision: Union[str, Sequence[str], None] = "20261130_game_rewards"
branch_labels: Union[str, Sequence[str], None] = None
depends_on: Union[str, Sequence[str], None] = None


def upgrade() -> None:
    op.create_table(
        "barber_slot_spins",
        sa.Column("id", sa.Integer(), nullable=False),
        sa.Column("client_id", sa.Integer(), nullable=False),
        sa.Column("play_date", sa.Date(), nullable=False),
        sa.Column("spin_number", sa.Integer(), nullable=False),
        sa.Column("symbols_json", sa.Text(), nullable=False),
        sa.Column("reward_id", sa.Integer(), nullable=True),
        sa.Column("created_at", sa.DateTime(), nullable=False),
        sa.Column("updated_at", sa.DateTime(), nullable=False),
        sa.CheckConstraint(
            "spin_number BETWEEN 1 AND 3",
            name="ck_barber_slot_spins_number",
        ),
        sa.ForeignKeyConstraint(
            ["client_id"],
            ["clients.client_id"],
            name="fk_barber_slot_spins_client_id_clients",
            ondelete="CASCADE",
        ),
        sa.ForeignKeyConstraint(
            ["reward_id"],
            ["game_rewards.id"],
            name="fk_barber_slot_spins_reward_id_game_rewards",
            ondelete="SET NULL",
        ),
        sa.PrimaryKeyConstraint("id"),
        sa.UniqueConstraint(
            "client_id", "play_date", "spin_number",
            name="uq_barber_slot_spins_client_date_number",
        ),
        sa.UniqueConstraint("reward_id", name="uq_barber_slot_spins_reward_id"),
    )


def downgrade() -> None:
    op.drop_table("barber_slot_spins")
