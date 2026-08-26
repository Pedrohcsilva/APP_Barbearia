"""Authentication service: business logic for login and token management."""

import logging
import uuid

from jose import JWTError
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.security import (
    create_access_token,
    create_refresh_token,
    decode_token,
    hash_password,
    verify_password,
)
from app.models.user import User
from app.repositories import user_repository

logger = logging.getLogger(__name__)


class AuthenticationError(Exception):
    """Raised when authentication fails."""
    pass


class TokenError(Exception):
    """Raised when token validation fails."""
    pass


async def authenticate_user(
    db: AsyncSession, email: str, password: str
) -> User:
    """Authenticate a user with email and password."""
    user = await user_repository.get_user_by_email(db, email)

    if user is None:
        hash_password("dummy_password_timing_attack_prevention")
        logger.warning("Login attempt with non-existent email: %s", email)
        raise AuthenticationError("Credenciais inválidas.")

    if not user.hashed_password or not verify_password(password, user.hashed_password):
        logger.warning("Failed login attempt for user: %s", user.id)
        raise AuthenticationError("Credenciais inválidas.")

    if not user.is_active:
        logger.warning("Login attempt for inactive user: %s", user.id)
        raise AuthenticationError("Conta desativada.")

    return user


async def authenticate_by_phone(
    db: AsyncSession, phone: str, password: str
) -> User:
    """Authenticate a user with phone number and password."""
    user = await user_repository.get_user_by_phone(db, phone)

    if user is None:
        hash_password("dummy_password_timing_attack_prevention")
        logger.warning("Login attempt with non-existent phone: %s", phone)
        raise AuthenticationError("Credenciais inválidas.")

    if not user.hashed_password or not verify_password(password, user.hashed_password):
        logger.warning("Failed login attempt for user: %s", user.id)
        raise AuthenticationError("Credenciais inválidas.")

    if not user.is_active:
        logger.warning("Login attempt for inactive user: %s", user.id)
        raise AuthenticationError("Conta desativada.")

    return user


def generate_tokens(user_id: uuid.UUID, is_guest: bool = False) -> dict:
    """Generate access and refresh tokens for a user."""
    access_token = create_access_token(subject=str(user_id))
    refresh_token = create_refresh_token(subject=str(user_id))

    return {
        "access_token": access_token,
        "refresh_token": refresh_token,
        "token_type": "bearer",
        "is_guest": is_guest,
    }


async def refresh_access_token(
    db: AsyncSession, refresh_token: str
) -> dict:
    """Validate a refresh token and issue new tokens."""
    try:
        payload = decode_token(refresh_token)
    except JWTError:
        raise TokenError("Token inválido ou expirado.")

    if payload.get("type") != "refresh":
        raise TokenError("Tipo de token inválido.")

    user_id = payload.get("sub")
    if user_id is None:
        raise TokenError("Token inválido.")

    user = await user_repository.get_user_by_id(db, uuid.UUID(user_id))

    if user is None:
        raise TokenError("Usuário não encontrado.")

    if not user.is_active:
        raise TokenError("Conta desativada.")

    return generate_tokens(user.id, is_guest=(user.role == "GUEST"))


async def register_user(
    db: AsyncSession, name: str, email: str, password: str
) -> User:
    """Register a new user with email."""
    existing = await user_repository.get_user_by_email(db, email)
    if existing is not None:
        raise ValueError("Email já cadastrado.")

    user = User(
        name=name,
        email=email,
        hashed_password=hash_password(password),
        role="CLIENT",
    )

    return await user_repository.create_user(db, user)


async def register_by_phone(
    db: AsyncSession, name: str, phone: str, password: str
) -> User:
    """Register a new user with phone number."""
    existing = await user_repository.get_user_by_phone(db, phone)
    if existing is not None:
        raise ValueError("Celular já cadastrado.")

    user = User(
        name=name,
        phone=phone,
        hashed_password=hash_password(password),
        role="CLIENT",
    )

    return await user_repository.create_user(db, user)


async def create_guest_session(db: AsyncSession) -> tuple[User, dict]:
    """Create a temporary guest user and generate tokens."""
    guest_id = uuid.uuid4()
    guest_name = f"Convidado"

    user = User(
        id=guest_id,
        name=guest_name,
        role="GUEST",
    )

    created_user = await user_repository.create_user(db, user)
    tokens = generate_tokens(created_user.id, is_guest=True)

    return created_user, tokens
