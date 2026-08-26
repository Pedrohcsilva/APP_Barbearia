"""Pydantic schemas for Notification entity."""

import uuid
from datetime import datetime

from pydantic import BaseModel


class NotificationResponse(BaseModel):
    """Schema for notification data in API responses."""

    id: uuid.UUID
    user_id: uuid.UUID
    title: str
    message: str
    notification_type: str
    is_read: bool
    created_at: datetime

    model_config = {"from_attributes": True}


class NotificationCreate(BaseModel):
    """Schema for creating a notification."""

    user_id: uuid.UUID
    title: str
    message: str
    notification_type: str = "INFO"
