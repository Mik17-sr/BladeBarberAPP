from fastapi import FastAPI, Request
from fastapi.encoders import jsonable_encoder
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from fastapi.staticfiles import StaticFiles
from starlette.exceptions import HTTPException as StarletteHTTPException

from app.api.routes.shared import IMAGE_DIR
from app.api.routes.admin import router as admin_router
from app.api.routes.auth import router as auth_router
from app.api.routes.barber import router as barber_router
from app.api.routes.client import router as client_router
from app.api.routes.games import router as games_router
from app.api.routes.shared import router as shared_router
from app.core.config import settings

settings.validate_security()

app = FastAPI(
    title="BladeBarber API",
    description="English-language JSON API for BladeBarber.",
    version="0.1.0",
    default_response_class=JSONResponse,
)

if settings.allowed_origins:
    app.add_middleware(
        CORSMiddleware,
        allow_origins=settings.allowed_origins,
        allow_credentials=False,
        allow_methods=["*"],
        allow_headers=["Authorization", "Content-Type"],
    )

app.include_router(auth_router)
app.include_router(client_router)
app.include_router(games_router)
app.include_router(shared_router)
app.include_router(barber_router)
app.include_router(admin_router)
app.mount(
    "/publicaciones",
    StaticFiles(directory=str(IMAGE_DIR), check_dir=False),
    name="post_images",
)


@app.get("/health", tags=["System"])
def health():
    return {"status": "ok"}


@app.exception_handler(StarletteHTTPException)
async def http_exception_handler(request: Request, exc: StarletteHTTPException):
    return JSONResponse(
        content={"detail": exc.detail},
        status_code=exc.status_code,
        headers=exc.headers,
    )


# --- TEMP DIAGNOSTIC (remove after debugging the barber queue 422) ---
import json as _diag_json
from datetime import datetime as _diag_dt
from pathlib import Path as _DiagPath

_DIAG_LOG = _DiagPath(__file__).resolve().parent.parent / "debug_4xx.log"


@app.middleware("http")
async def _diag_log_errors(request: Request, call_next):
    body = await request.body()
    response = await call_next(request)
    if response.status_code >= 400:
        chunks = [chunk async for chunk in response.body_iterator]
        payload = b"".join(chunks)
        with _DIAG_LOG.open("a", encoding="utf-8") as log:
            log.write(_diag_json.dumps({
                "at": _diag_dt.now().isoformat(timespec="seconds"),
                "method": request.method,
                "path": request.url.path,
                "query": str(request.url.query),
                "status": response.status_code,
                "request_body": body.decode("utf-8", "replace")[:500],
                "response": payload.decode("utf-8", "replace")[:800],
            }, ensure_ascii=False) + "\n")
        from starlette.responses import Response as _DiagResponse
        return _DiagResponse(
            content=payload,
            status_code=response.status_code,
            headers=dict(response.headers),
            media_type=response.media_type,
        )
    return response
# --- END TEMP DIAGNOSTIC ---


@app.exception_handler(RequestValidationError)
async def validation_exception_handler(request: Request, exc: RequestValidationError):
    return JSONResponse(
        content={"detail": jsonable_encoder(exc.errors())},
        status_code=422,
    )
