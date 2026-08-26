import uuid
from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.ext.asyncio import AsyncSession
from app.core.database import get_db
from app.dependencies.auth import get_current_user
from app.models.service import Service
from app.models.user import User
from app.schemas.service import ServiceCreate, ServiceResponse, ServiceUpdate
from app.repositories import service_repository

from app.dependencies.rbac import require_role

router = APIRouter(prefix="/api/v1/services", tags=["Services"])


@router.get("", response_model=list[ServiceResponse])
async def list_services(active_only: bool = True, db: AsyncSession = Depends(get_db)):
    return await service_repository.get_all_services(db, active_only=active_only)


@router.post("", response_model=ServiceResponse, status_code=status.HTTP_201_CREATED)
async def create_service(
    request: ServiceCreate,
    db: AsyncSession = Depends(get_db),
    current_user: User = Depends(require_role(["BARBER", "ADMIN"]))
):
    service = Service(
        name=request.name,
        description=request.description,
        duration_minutes=request.duration_minutes,
        price=request.price,
        is_active=request.is_active
    )
    return await service_repository.create_service(db, service)
