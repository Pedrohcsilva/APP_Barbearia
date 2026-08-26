"""Pydantic schemas for Client entity."""

import uuid
from datetime import datetime
from pydantic import BaseModel, Field


class ClientBase(BaseModel):
    name: str = Field(..., min_length=2, max_length=255)
    phone: str = Field(..., min_length=8, max_length=30)
    email: str | None = None


class ClientCreate(ClientBase):
    pass


class ClientUpdate(BaseModel):
    name: str | None = Field(None, min_length=2, max_length=255)
    phone: str | None = Field(None, min_length=8, max_length=30)
    email: str | None = None


class ClientResponse(ClientBase):
    id: uuid.UUID
    created_at: datetime
    updated_at: datetime

    model_config = {"from_attributes": True}
