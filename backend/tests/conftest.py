import os
import tempfile
from pathlib import Path


_TEST_DATABASE_DIRECTORY = tempfile.TemporaryDirectory(prefix="bladebarber-tests-")
_TEST_DATABASE_PATH = Path(_TEST_DATABASE_DIRECTORY.name) / "test.db"
os.environ["DATABASE_URL"] = f"sqlite:///{_TEST_DATABASE_PATH.as_posix()}"


def pytest_sessionfinish(session, exitstatus):
    from app.infrastructure.database import engine

    engine.dispose()
    _TEST_DATABASE_DIRECTORY.cleanup()
