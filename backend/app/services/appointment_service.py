"""Service implementing appointment booking logic with strict Double-Booking concurrency prevention and time slot calculation."""

import uuid
from datetime import datetime, time, timedelta, timezone
from sqlalchemy import and_, or_, select
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.orm import selectinload

from app.models.appointment import Appointment
from app.models.client import Client
from app.models.service import Service
from app.repositories import client_repository, service_repository
from app.schemas.appointment import TimeSlot


class ConcurrencyConflictError(Exception):
    """Raised when an appointment slot conflict is detected."""
    pass


async def check_barber_availability(
    db: AsyncSession,
    barber_id: uuid.UUID,
    start_time: datetime,
    end_time: datetime,
    exclude_appointment_id: uuid.UUID | None = None
) -> bool:
    conditions = [
        Appointment.barber_id == barber_id,
        Appointment.status != "CANCELLED",
        Appointment.start_time < end_time,
        Appointment.end_time > start_time,
    ]
    if exclude_appointment_id is not None:
        conditions.append(Appointment.id != exclude_appointment_id)

    query = select(Appointment.id).where(and_(*conditions)).with_for_update().limit(1)
    result = await db.execute(query)
    return result.scalar_one_or_none() is None


async def get_available_slots(
    db: AsyncSession,
    barber_id: uuid.UUID,
    target_date: datetime,
    duration_minutes: int = 30,
    opening_hour: int = 8,
    closing_hour: int = 19
) -> list[TimeSlot]:
    """Generates available time slots for a given barber on a target date."""
    base_date = datetime(target_date.year, target_date.month, target_date.day, tzinfo=timezone.utc)
    slots: list[TimeSlot] = []

    current_slot_start = base_date.replace(hour=opening_hour, minute=0, second=0)
    end_of_day = base_date.replace(hour=closing_hour, minute=0, second=0)

    # Fetch all active appointments for the barber on that day
    day_start = base_date
    day_end = base_date + timedelta(days=1)
    query = select(Appointment).where(
        and_(
            Appointment.barber_id == barber_id,
            Appointment.status != "CANCELLED",
            Appointment.start_time >= day_start,
            Appointment.start_time < day_end
        )
    )
    result = await db.execute(query)
    existing_appointments = list(result.scalars().all())

    while current_slot_start + timedelta(minutes=duration_minutes) <= end_of_day:
        slot_end = current_slot_start + timedelta(minutes=duration_minutes)

        # Check overlap
        is_free = True
        for appt in existing_appointments:
            if current_slot_start < appt.end_time and slot_end > appt.start_time:
                is_free = False
                break

        slots.append(
            TimeSlot(
                start_time=current_slot_start,
                end_time=slot_end,
                is_available=is_free
            )
        )
        current_slot_start += timedelta(minutes=30)  # 30-min grid intervals

    return slots


async def create_appointment(
    db: AsyncSession,
    barber_id: uuid.UUID,
    service_id: uuid.UUID,
    start_time: datetime,
    client_id: uuid.UUID | None = None,
    client_name: str | None = None,
    client_phone: str | None = None,
    notes: str | None = None
) -> Appointment:
    service = await service_repository.get_service_by_id(db, service_id)
    if not service or not service.is_active:
        raise ValueError("Serviço inválido ou indisponível.")

    end_time = start_time + timedelta(minutes=service.duration_minutes)

    # Robust Client resolution
    client = None
    if client_id is not None:
        client = await client_repository.get_client_by_id(db, client_id)

    if client is None and client_phone:
        client = await client_repository.get_client_by_phone(db, client_phone)

    if client is None:
        if not client_name:
            client_name = "Cliente"
        if not client_phone:
            client_phone = "11999990000"
        client = await client_repository.create_client(
            db, Client(name=client_name, phone=client_phone)
        )

    resolved_client_id = client.id

    is_available = await check_barber_availability(db, barber_id, start_time, end_time)
    if not is_available:
        raise ConcurrencyConflictError("O barbeiro já possui um agendamento conflitante neste horário.")

    appointment = Appointment(
        client_id=resolved_client_id,
        barber_id=barber_id,
        service_id=service_id,
        start_time=start_time,
        end_time=end_time,
        status="SCHEDULED",
        notes=notes,
    )
    db.add(appointment)
    await db.flush()

    # Eager load relationships for clean serialization
    query = select(Appointment).options(
        selectinload(Appointment.client),
        selectinload(Appointment.service),
        selectinload(Appointment.barber)
    ).where(Appointment.id == appointment.id)
    result = await db.execute(query)
    return result.scalar_one()


async def update_appointment_status(
    db: AsyncSession,
    appointment_id: uuid.UUID,
    new_status: str,
    barber_id: uuid.UUID | None = None,
    client_id: uuid.UUID | None = None,
    client_phone: str | None = None
) -> Appointment | None:
    query = select(Appointment).options(
        selectinload(Appointment.client),
        selectinload(Appointment.service),
        selectinload(Appointment.barber)
    ).outerjoin(Client, Appointment.client_id == Client.id).where(
        Appointment.id == appointment_id
    )

    if barber_id:
        query = query.where(Appointment.barber_id == barber_id)
    elif client_id or client_phone:
        query = query.where(
            or_(
                Appointment.client_id == client_id,
                Client.phone == client_phone
            )
        )

    result = await db.execute(query)
    appointment = result.scalars().first()
    if not appointment:
        return None

    appointment.status = new_status
    await db.flush()
    await db.refresh(appointment)
    return appointment


async def get_appointments_by_date(
    db: AsyncSession,
    date_target: datetime,
    barber_id: uuid.UUID | None = None,
    client_id: uuid.UUID | None = None,
    client_phone: str | None = None
) -> list[Appointment]:
    start_of_day = datetime(date_target.year, date_target.month, date_target.day, 0, 0, 0, tzinfo=timezone.utc)
    end_of_day = start_of_day + timedelta(days=1)

    query = select(Appointment).options(
        selectinload(Appointment.client),
        selectinload(Appointment.service),
        selectinload(Appointment.barber)
    ).where(
        and_(
            Appointment.start_time >= start_of_day,
            Appointment.start_time < end_of_day
        )
    )
    if barber_id:
        query = query.where(Appointment.barber_id == barber_id)
    elif client_id or client_phone:
        query = query.outerjoin(Client, Appointment.client_id == Client.id).where(
            or_(
                Appointment.client_id == client_id,
                Client.phone == client_phone
            )
        )

    query = query.order_by(Appointment.start_time.asc())
    result = await db.execute(query)
    return list(result.scalars().all())
