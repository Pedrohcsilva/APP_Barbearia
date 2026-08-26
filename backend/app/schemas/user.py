"""Pydantic schemas for User entity."""

import uuid
from datetime import datetime

from pydantic import BaseModel, Field


class UserResponse(BaseModel):
    """Schema for user data in API responses."""

    id: uuid.UUID
    name: str
    email: str | None = None
    phone: str | None = None
    role: str = "CLIENT"
    is_active: bool
    is_guest: bool = False
    created_at: datetime
    updated_at: datetime

    model_config = {"from_attributes": True}


class UserCreate(BaseModel):
    """Schema for creating a new user (email-based)."""

    name: str = Field(..., min_length=2, max_length=255)
    email: str = Field(..., min_length=5, max_length=255)
    password: str = Field(..., min_length=6, max_length=128)


class UserUpdate(BaseModel):
    """Schema for updating user profile."""

    name: str | None = Field(None, min_length=2, max_length=255)
    phone: str | None = Field(None, min_length=8, max_length=30)
    email: str | None = Field(None, min_length=5, max_length=255)


class UserPasswordUpdate(BaseModel):
    """Schema for updating user password."""

    current_password: str = Field(..., min_length=6, max_length=128)
    new_password: str = Field(..., min_length=6, max_length=128)
