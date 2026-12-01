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


@app.exception_handler(RequestValidationError)
async def validation_exception_handler(request: Request, exc: RequestValidationError):
    return JSONResponse(
        content={"detail": jsonable_encoder(exc.errors())},
        status_code=422,
    )
