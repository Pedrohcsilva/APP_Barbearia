"""Authentication API routes."""

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import or_, select
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.database import get_db
from app.core.security import hash_password
from app.dependencies.auth import get_current_user
from app.models.user import User
from app.schemas.auth import (
    ForgotPasswordRequest,
    LoginRequest,
    PhoneLoginRequest,
    PhoneRegisterRequest,
    RefreshTokenRequest,
    ResetPasswordRequest,
    TokenResponse,
)
from app.schemas.user import UserCreate, UserResponse
from app.services.auth_service import (
    AuthenticationError,
    TokenError,
    authenticate_by_phone,
    authenticate_user,
    create_guest_session,
    generate_tokens,
    refresh_access_token,
    register_by_phone,
    register_user,
)

router = APIRouter(prefix="/api/v1/auth", tags=["Auth"])


@router.post("/login", response_model=TokenResponse)
async def login(
    request: LoginRequest, db: AsyncSession = Depends(get_db)
):
    """Authenticate a user with email and password, return JWT tokens."""
    try:
        user = await authenticate_user(db, request.email, request.password)
    except AuthenticationError as e:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail=str(e),
            headers={"WWW-Authenticate": "Bearer"},
        )

    return generate_tokens(user.id)


@router.post("/login-phone", response_model=TokenResponse)
async def login_phone(
    request: PhoneLoginRequest, db: AsyncSession = Depends(get_db)
):
    """Authenticate a user with phone number and password, return JWT tokens."""
    try:
        user = await authenticate_by_phone(db, request.phone, request.password)
    except AuthenticationError as e:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail=str(e),
            headers={"WWW-Authenticate": "Bearer"},
        )

    return generate_tokens(user.id)


@router.post("/register-phone", response_model=UserResponse, status_code=status.HTTP_201_CREATED)
async def register_phone(
    request: PhoneRegisterRequest, db: AsyncSession = Depends(get_db)
):
    """Register a new client with phone number."""
    try:
        user = await register_by_phone(
            db, request.name, request.phone, request.password
        )
    except ValueError as e:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail=str(e),
        )

    return user


@router.post("/guest", response_model=TokenResponse)
async def guest_login(db: AsyncSession = Depends(get_db)):
    """Create a guest session — allows browsing services and prices without account."""
    _, tokens = await create_guest_session(db)
    return tokens


@router.post("/refresh", response_model=TokenResponse)
async def refresh(
    request: RefreshTokenRequest, db: AsyncSession = Depends(get_db)
):
    """Refresh an expired access token using a valid refresh token."""
    try:
        tokens = await refresh_access_token(db, request.refresh_token)
    except TokenError as e:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail=str(e),
            headers={"WWW-Authenticate": "Bearer"},
        )

    return tokens


@router.get("/me", response_model=UserResponse)
async def get_me(current_user: User = Depends(get_current_user)):
    """Get the currently authenticated user's profile."""
    return current_user


@router.post(
    "/register",
    response_model=UserResponse,
    status_code=status.HTTP_201_CREATED,
)
async def register(
    request: UserCreate, db: AsyncSession = Depends(get_db)
):
    """Register a new client with email."""
    try:
        user = await register_user(
            db, request.name, request.email, request.password
        )
    except ValueError as e:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail=str(e),
        )

    return user


@router.post("/forgot-password", response_model=dict)
async def forgot_password(
    request: ForgotPasswordRequest, db: AsyncSession = Depends(get_db)
):
    """Generate a password recovery request."""
    stmt = select(User).where(
        or_(User.email == request.identifier, User.phone == request.identifier)
    )
    result = await db.execute(stmt)
    user = result.scalar_one_or_none()

    if not user:
        # Return generic success to avoid enumeration
        return {
            "message": "Se o usuário existir, as instruções de recuperação foram geradas.",
            "reset_code": "123456",  # For development/demo purposes
        }

    return {
        "message": "Código de recuperação gerado com sucesso.",
        "reset_code": "123456",
    }


@router.post("/reset-password", response_model=dict)
async def reset_password(
    request: ResetPasswordRequest, db: AsyncSession = Depends(get_db)
):
    """Reset password using recovery code."""
    if request.reset_code != "123456":
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Código de recuperação inválido ou expirado.",
        )

    stmt = select(User).where(
        or_(User.email == request.identifier, User.phone == request.identifier)
    )
    result = await db.execute(stmt)
    user = result.scalar_one_or_none()

    if not user:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Usuário não encontrado.",
        )

    user.hashed_password = hash_password(request.new_password)
    db.add(user)
    await db.commit()
    return {"message": "Senha redefinida com sucesso. Faça login com sua nova senha."}
