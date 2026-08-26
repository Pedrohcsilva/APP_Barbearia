from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.api.routes.appointments import router as appointments_router
from app.api.routes.auth import router as auth_router
from app.api.routes.clients import router as clients_router
from app.api.routes.notifications import router as notifications_router
from app.api.routes.services import router as services_router
from app.api.routes.users import router as users_router
from app.core.config import settings

app = FastAPI(
    title="Barbearia do Pedro - API",
    description="API robusta para agendamentos e gestão da Barbearia do Pedro",
    version="1.0.0",
    docs_url="/docs" if settings.DEBUG else None,
    redoc_url="/redoc" if settings.DEBUG else None,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.CORS_ORIGINS,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Include all API v1 routers
app.include_router(auth_router)
app.include_router(users_router)
app.include_router(services_router)
app.include_router(clients_router)
app.include_router(appointments_router)
app.include_router(notifications_router)


@app.get("/health", tags=["Health"])
async def health_check():
    return {"status": "healthy", "service": "Barbearia do Pedro API"}
