"""Pydantic schemas for authentication endpoints."""

import re
from pydantic import BaseModel, Field, field_validator


class LoginRequest(BaseModel):
    """Schema for login request (email + password)."""

    email: str = Field(
        ..., min_length=5, max_length=255, examples=["pedro@barbearia.com"]
    )
    password: str = Field(..., min_length=6, max_length=128)


class PhoneLoginRequest(BaseModel):
    """Schema for login request (phone + password)."""

    phone: str = Field(..., min_length=10, max_length=15, examples=["11999998888"])
    password: str = Field(..., min_length=6, max_length=128)

    @field_validator("phone")
    @classmethod
    def validate_phone(cls, v: str) -> str:
        cleaned = re.sub(r"[^0-9]", "", v)
        if len(cleaned) < 10 or len(cleaned) > 13:
            raise ValueError("Número de celular inválido.")
        return cleaned


class PhoneRegisterRequest(BaseModel):
    """Schema for registration via phone number."""

    name: str = Field(..., min_length=2, max_length=255)
    phone: str = Field(..., min_length=10, max_length=15, examples=["11999998888"])
    password: str = Field(..., min_length=6, max_length=128)

    @field_validator("phone")
    @classmethod
    def validate_phone(cls, v: str) -> str:
        cleaned = re.sub(r"[^0-9]", "", v)
        if len(cleaned) < 10 or len(cleaned) > 13:
            raise ValueError("Número de celular inválido.")
        return cleaned


class TokenResponse(BaseModel):
    """Schema for authentication token response."""

    access_token: str
    refresh_token: str
    token_type: str = "bearer"
    is_guest: bool = False


class RefreshTokenRequest(BaseModel):
    """Schema for token refresh request."""

    refresh_token: str


class ForgotPasswordRequest(BaseModel):
    """Schema for forgot password request."""

    identifier: str = Field(..., min_length=5, max_length=255, description="Email ou Celular cadastrado")


class ResetPasswordRequest(BaseModel):
    """Schema for password reset request."""

    identifier: str = Field(..., min_length=5, max_length=255)
    reset_code: str = Field(..., min_length=4, max_length=10)
    new_password: str = Field(..., min_length=6, max_length=128)
