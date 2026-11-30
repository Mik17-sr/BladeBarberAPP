import os
import sqlite3
import subprocess
import sys
import tempfile
from contextlib import closing
from pathlib import Path

from sqlalchemy import create_engine, inspect

from app.infrastructure.models import Base


ROOT = Path(__file__).resolve().parents[1]
LEGACY_REVISION = "7d4fde5a60e5"


def _alembic(database_url: str, *arguments: str) -> None:
    environment = os.environ.copy()
    environment["DATABASE_URL"] = database_url
    environment["DIRECT_URL"] = database_url
    result = subprocess.run(
        [sys.executable, "-m", "alembic", *arguments],
        cwd=ROOT,
        env=environment,
        capture_output=True,
        text=True,
        check=False,
    )
    assert result.returncode == 0, result.stdout + result.stderr


def test_english_schema_migration_preserves_data_and_can_be_reversed():
    with tempfile.NamedTemporaryFile(suffix=".db", delete=False) as database_file:
        database_path = Path(database_file.name)
    database_url = f"sqlite:///{database_path.as_posix()}"

    try:
        _alembic(database_url, "upgrade", LEGACY_REVISION)
        with closing(sqlite3.connect(database_path)) as connection:
            connection.execute(
                """
                INSERT INTO usuarios
                    (id_usuario, nombre, email, usuario, contrasena, rol, estado, created_at, updated_at)
                VALUES
                    (1, 'English Barber', 'barber@example.com', 'barber', 'hash', 'barbero', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                    (2, 'English Client', 'client@example.com', 'client', 'hash', 'cliente', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """
            )
            connection.execute("INSERT INTO barberos (id_barbero, created_at, updated_at) VALUES (1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
            connection.execute("INSERT INTO clientes (id_cliente, created_at, updated_at) VALUES (2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
            connection.execute(
                """
                INSERT INTO citas
                    (id_cita, fecha_cita, hora_cita, estado, id_cliente, id_barbero, created_at, updated_at)
                VALUES
                    (1, '2026-12-20', '09:00:00', 'Pendiente', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """
            )
            connection.execute(
                """
                INSERT INTO inventario
                    (id, nombre, unidad_medida, cantidad_actual, cantidad_minima, alerta_activa, created_at, updated_at)
                VALUES
                    (1, 'Shampoo', 'unidad', 5, 1, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """
            )
            connection.commit()

        _alembic(database_url, "upgrade", "head")
        _alembic(database_url, "check")
        with closing(sqlite3.connect(database_path)) as connection:
            tables = {row[0] for row in connection.execute("SELECT name FROM sqlite_master WHERE type = 'table'")}
            assert "users" in tables and "usuarios" not in tables
            assert "appointments" in tables and "citas" not in tables
            user_columns = {row[1] for row in connection.execute("PRAGMA table_info(users)")}
            assert {"user_id", "name", "username", "password_hash", "role", "is_active"} <= user_columns
            assert connection.execute("SELECT role FROM users WHERE user_id = 1").fetchone()[0] == "barber"
            assert connection.execute("SELECT role FROM users WHERE user_id = 2").fetchone()[0] == "client"
            assert connection.execute("SELECT status FROM appointments WHERE appointment_id = 1").fetchone()[0] == "pending"
            assert connection.execute("SELECT unit FROM inventory_items WHERE id = 1").fetchone()[0] == "unit"
            assert connection.execute("PRAGMA foreign_key_check").fetchall() == []

        migrated_engine = create_engine(database_url)
        try:
            inspector = inspect(migrated_engine)
            actual_tables = set(inspector.get_table_names()) - {"alembic_version"}
            assert actual_tables == set(Base.metadata.tables)
            for table_name, table in Base.metadata.tables.items():
                actual_columns = {column["name"] for column in inspector.get_columns(table_name)}
                assert actual_columns == {column.name for column in table.columns}, table_name
            user_indexes = {index["name"] for index in inspector.get_indexes("users")}
            assert {"ix_users_email", "ix_users_username"} <= user_indexes
            notification_indexes = {index["name"] for index in inspector.get_indexes("notifications")}
            assert "ix_notifications_user_id" in notification_indexes
        finally:
            migrated_engine.dispose()

        _alembic(database_url, "downgrade", LEGACY_REVISION)
        with closing(sqlite3.connect(database_path)) as connection:
            tables = {row[0] for row in connection.execute("SELECT name FROM sqlite_master WHERE type = 'table'")}
            assert "usuarios" in tables and "users" not in tables
            assert connection.execute("SELECT rol FROM usuarios WHERE id_usuario = 1").fetchone()[0] == "barbero"
            assert connection.execute("SELECT estado FROM citas WHERE id_cita = 1").fetchone()[0] == "Pendiente"
    finally:
        database_path.unlink(missing_ok=True)
