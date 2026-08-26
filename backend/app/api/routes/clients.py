from fastapi import APIRouter, Depends, Query, status
from sqlalchemy.ext.asyncio import AsyncSession
from app.core.database import get_db
from app.dependencies.auth import get_current_user
from app.models.client import Client
from app.models.user import User
from app.schemas.client import ClientCreate, ClientResponse
from app.repositories import client_repository

from app.dependencies.rbac import require_role

router = APIRouter(prefix="/api/v1/clients", tags=["Clients"])


@router.get("", response_model=list[ClientResponse])
async def list_clients(
    search: str | None = None,
    limit: int = Query(50, ge=1, le=100),
    offset: int = Query(0, ge=0),
    db: AsyncSession = Depends(get_db),
    current_user: User = Depends(require_role(["BARBER", "ADMIN"]))
):
    return await client_repository.get_clients(db, search=search, limit=limit, offset=offset)


@router.post("", response_model=ClientResponse, status_code=status.HTTP_201_CREATED)
async def create_client(
    request: ClientCreate,
    db: AsyncSession = Depends(get_db),
    current_user: User = Depends(require_role(["BARBER", "ADMIN"]))
):
    client = Client(name=request.name, phone=request.phone, email=request.email)
    return await client_repository.create_client(db, client)
