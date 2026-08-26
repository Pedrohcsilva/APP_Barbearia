import uuid
from datetime import datetime, timezone
from fastapi import APIRouter, Depends, HTTPException, Query, status
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from app.core.database import get_db
from app.dependencies.auth import get_current_user
from app.models.user import User
from app.schemas.appointment import (
    AppointmentCreate,
    AppointmentResponse,
    AppointmentStatusUpdate,
    TimeSlot
)
from app.services import appointment_service
from app.services.appointment_service import ConcurrencyConflictError

router = APIRouter(prefix="/api/v1/appointments", tags=["Appointments"])


@router.get("", response_model=list[AppointmentResponse])
async def get_appointments(
    date: datetime = Query(default_factory=lambda: datetime.now(timezone.utc)),
    db: AsyncSession = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    if current_user.role in ("CLIENT", "GUEST"):
        return await appointment_service.get_appointments_by_date(
            db, date, client_phone=current_user.phone, client_id=current_user.id
        )
    else:
        return await appointment_service.get_appointments_by_date(
            db, date
        )


@router.get("/available-slots", response_model=list[TimeSlot])
async def get_available_slots(
    date: datetime = Query(...),
    barber_id: uuid.UUID | None = Query(None),
    duration_minutes: int = Query(30, ge=10, le=240),
    db: AsyncSession = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Calculates available time slots for a barber on a specific date."""
    resolved_barber_id = barber_id
    if not resolved_barber_id:
        if current_user.role in ("BARBER", "ADMIN"):
            resolved_barber_id = current_user.id
        else:
            stmt = select(User).where(User.role.in_(["BARBER", "ADMIN"])).limit(1)
            res = await db.execute(stmt)
            default_barber = res.scalar_one_or_none()
            resolved_barber_id = default_barber.id if default_barber else current_user.id

    return await appointment_service.get_available_slots(
        db=db,
        barber_id=resolved_barber_id,
        target_date=date,
        duration_minutes=duration_minutes
    )


@router.post("", response_model=AppointmentResponse, status_code=status.HTTP_201_CREATED)
async def create_appointment(
    request: AppointmentCreate,
    db: AsyncSession = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    # Resolve barber_id if not explicitly provided
    resolved_barber_id = request.barber_id
    if not resolved_barber_id:
        if current_user.role in ("BARBER", "ADMIN"):
            resolved_barber_id = current_user.id
        else:
            stmt = select(User).where(User.role.in_(["BARBER", "ADMIN"])).limit(1)
            res = await db.execute(stmt)
            default_barber = res.scalar_one_or_none()
            resolved_barber_id = default_barber.id if default_barber else current_user.id

    # Resolve client details
    client_name = request.client_name or current_user.name
    client_phone = request.client_phone or current_user.phone

    try:
        return await appointment_service.create_appointment(
            db=db,
            barber_id=resolved_barber_id,
            service_id=request.service_id,
            start_time=request.start_time,
            client_id=request.client_id,
            client_name=client_name,
            client_phone=client_phone,
            notes=request.notes
        )
    except ConcurrencyConflictError as e:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail=str(e)
        )
    except ValueError as e:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=str(e)
        )


@router.patch("/{appointment_id}/status", response_model=AppointmentResponse)
async def update_status(
    appointment_id: uuid.UUID,
    request: AppointmentStatusUpdate,
    db: AsyncSession = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    if current_user.role in ("CLIENT", "GUEST"):
        if request.status != "CANCELLED":
            raise HTTPException(
                status_code=status.HTTP_403_FORBIDDEN,
                detail="Clientes só podem cancelar agendamentos."
            )
        appointment = await appointment_service.update_appointment_status(
            db=db,
            appointment_id=appointment_id,
            new_status=request.status,
            client_id=current_user.id,
            client_phone=current_user.phone
        )
    else:
        # BARBER or ADMIN can update any appointment status
        appointment = await appointment_service.update_appointment_status(
            db=db,
            appointment_id=appointment_id,
            new_status=request.status
        )
        
    if not appointment:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Agendamento não encontrado ou acesso negado."
        )
    return appointment
