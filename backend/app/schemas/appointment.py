"""Pydantic schemas for Appointment entity."""

import uuid
from datetime import datetime
from pydantic import BaseModel, Field
from app.schemas.client import ClientResponse
from app.schemas.service import ServiceResponse
from app.schemas.user import UserResponse


class AppointmentCreate(BaseModel):
    client_id: uuid.UUID | None = None
    client_name: str | None = None
    client_phone: str | None = None
    barber_id: uuid.UUID | None = None
    service_id: uuid.UUID
    start_time: datetime
    notes: str | None = None


class AppointmentStatusUpdate(BaseModel):
    status: str = Field(..., pattern="^(SCHEDULED|CONFIRMED|COMPLETED|CANCELLED)$")


class AppointmentResponse(BaseModel):
    id: uuid.UUID
    client_id: uuid.UUID
    barber_id: uuid.UUID
    service_id: uuid.UUID
    start_time: datetime
    end_time: datetime
    status: str
    notes: str | None = None
    created_at: datetime
    updated_at: datetime

    client: ClientResponse | None = None
    service: ServiceResponse | None = None
    barber: UserResponse | None = None

    model_config = {"from_attributes": True}


class TimeSlot(BaseModel):
    start_time: datetime
    end_time: datetime
    is_available: bool
