"""Tests for authentication endpoints."""

import pytest
from httpx import AsyncClient


@pytest.mark.asyncio
class TestRegister:
    """Tests for POST /api/v1/auth/register."""

    async def test_register_success(self, client: AsyncClient):
        """Successful registration returns 201 with user data."""
        response = await client.post(
            "/api/v1/auth/register",
            json={
                "name": "Pedro Barbeiro",
                "email": "pedro@barbearia.com",
                "password": "senha_segura_123",
            },
        )
        assert response.status_code == 201
        data = response.json()
        assert data["name"] == "Pedro Barbeiro"
        assert data["email"] == "pedro@barbearia.com"
        assert "hashed_password" not in data
        assert data["is_active"] is True
        assert "id" in data

    async def test_register_duplicate_email(self, client: AsyncClient):
        """Duplicate email returns 409 Conflict."""
        user_data = {
            "name": "Pedro",
            "email": "duplicado@barbearia.com",
            "password": "senha_segura_123",
        }
        await client.post("/api/v1/auth/register", json=user_data)
        response = await client.post("/api/v1/auth/register", json=user_data)
        assert response.status_code == 409

    async def test_register_short_password(self, client: AsyncClient):
        """Password shorter than 6 chars returns 422."""
        response = await client.post(
            "/api/v1/auth/register",
            json={
                "name": "Teste",
                "email": "short@barbearia.com",
                "password": "123",
            },
        )
        assert response.status_code == 422

    async def test_register_missing_fields(self, client: AsyncClient):
        """Missing required fields returns 422."""
        response = await client.post(
            "/api/v1/auth/register",
            json={"name": "Teste"},
        )
        assert response.status_code == 422


@pytest.mark.asyncio
class TestLogin:
    """Tests for POST /api/v1/auth/login."""

    async def test_login_success(self, client: AsyncClient):
        """Valid credentials return access and refresh tokens."""
        await client.post(
            "/api/v1/auth/register",
            json={
                "name": "Login User",
                "email": "login@barbearia.com",
                "password": "senha_segura_123",
            },
        )

        response = await client.post(
            "/api/v1/auth/login",
            json={
                "email": "login@barbearia.com",
                "password": "senha_segura_123",
            },
        )
        assert response.status_code == 200
        data = response.json()
        assert "access_token" in data
        assert "refresh_token" in data
        assert data["token_type"] == "bearer"

    async def test_login_wrong_password(self, client: AsyncClient):
        """Wrong password returns 401."""
        await client.post(
            "/api/v1/auth/register",
            json={
                "name": "Wrong Pass",
                "email": "wrongpass@barbearia.com",
                "password": "senha_correta",
            },
        )

        response = await client.post(
            "/api/v1/auth/login",
            json={
                "email": "wrongpass@barbearia.com",
                "password": "senha_errada",
            },
        )
        assert response.status_code == 401

    async def test_login_nonexistent_email(self, client: AsyncClient):
        """Non-existent email returns 401 (same as wrong password)."""
        response = await client.post(
            "/api/v1/auth/login",
            json={
                "email": "naoexiste@barbearia.com",
                "password": "qualquer_senha",
            },
        )
        assert response.status_code == 401


@pytest.mark.asyncio
class TestMe:
    """Tests for GET /api/v1/auth/me."""

    async def test_get_me_authenticated(self, client: AsyncClient):
        """Valid token returns the user profile."""
        await client.post(
            "/api/v1/auth/register",
            json={
                "name": "Me User",
                "email": "me@barbearia.com",
                "password": "senha_segura_123",
            },
        )

        login_resp = await client.post(
            "/api/v1/auth/login",
            json={
                "email": "me@barbearia.com",
                "password": "senha_segura_123",
            },
        )
        token = login_resp.json()["access_token"]

        response = await client.get(
            "/api/v1/auth/me",
            headers={"Authorization": f"Bearer {token}"},
        )
        assert response.status_code == 200
        data = response.json()
        assert data["email"] == "me@barbearia.com"
        assert data["name"] == "Me User"

    async def test_get_me_no_token(self, client: AsyncClient):
        """No token returns 403 (HTTPBearer behavior)."""
        response = await client.get("/api/v1/auth/me")
        assert response.status_code == 403

    async def test_get_me_invalid_token(self, client: AsyncClient):
        """Invalid token returns 401."""
        response = await client.get(
            "/api/v1/auth/me",
            headers={"Authorization": "Bearer token_invalido"},
        )
        assert response.status_code == 401


@pytest.mark.asyncio
class TestRefreshToken:
    """Tests for POST /api/v1/auth/refresh."""

    async def test_refresh_success(self, client: AsyncClient):
        """Valid refresh token returns new token pair."""
        await client.post(
            "/api/v1/auth/register",
            json={
                "name": "Refresh User",
                "email": "refresh@barbearia.com",
                "password": "senha_segura_123",
            },
        )

        login_resp = await client.post(
            "/api/v1/auth/login",
            json={
                "email": "refresh@barbearia.com",
                "password": "senha_segura_123",
            },
        )
        refresh_token = login_resp.json()["refresh_token"]

        response = await client.post(
            "/api/v1/auth/refresh",
            json={"refresh_token": refresh_token},
        )
        assert response.status_code == 200
        data = response.json()
        assert "access_token" in data
        assert "refresh_token" in data

    async def test_refresh_with_access_token_rejected(self, client: AsyncClient):
        """Using access token for refresh is rejected."""
        await client.post(
            "/api/v1/auth/register",
            json={
                "name": "Bad Refresh",
                "email": "badrefresh@barbearia.com",
                "password": "senha_segura_123",
            },
        )

        login_resp = await client.post(
            "/api/v1/auth/login",
            json={
                "email": "badrefresh@barbearia.com",
                "password": "senha_segura_123",
            },
        )
        access_token = login_resp.json()["access_token"]

        response = await client.post(
            "/api/v1/auth/refresh",
            json={"refresh_token": access_token},
        )
        assert response.status_code == 401

    async def test_refresh_with_invalid_token(self, client: AsyncClient):
        """Invalid refresh token returns 401."""
        response = await client.post(
            "/api/v1/auth/refresh",
            json={"refresh_token": "token_invalido"},
        )
        assert response.status_code == 401


@pytest.mark.asyncio
class TestPhoneAuth:
    """Tests for phone-based registration and login."""

    async def test_register_phone_success(self, client: AsyncClient):
        """Successful phone registration returns 201 with user data."""
        response = await client.post(
            "/api/v1/auth/register-phone",
            json={
                "name": "Cliente Celular",
                "phone": "11999998888",
                "password": "senha_segura_123",
            },
        )
        assert response.status_code == 201
        data = response.json()
        assert data["name"] == "Cliente Celular"
        assert data["phone"] == "11999998888"
        assert data["role"] == "CLIENT"

    async def test_register_phone_duplicate(self, client: AsyncClient):
        """Duplicate phone returns 409 Conflict."""
        payload = {
            "name": "Cliente 1",
            "phone": "11988887777",
            "password": "senha_segura_123",
        }
        await client.post("/api/v1/auth/register-phone", json=payload)
        response = await client.post("/api/v1/auth/register-phone", json=payload)
        assert response.status_code == 409

    async def test_login_phone_success(self, client: AsyncClient):
        """Successful phone login returns access and refresh tokens."""
        await client.post(
            "/api/v1/auth/register-phone",
            json={
                "name": "Login Phone",
                "phone": "11977776666",
                "password": "senha_segura_123",
            },
        )
        response = await client.post(
            "/api/v1/auth/login-phone",
            json={
                "phone": "11977776666",
                "password": "senha_segura_123",
            },
        )
        assert response.status_code == 200
        data = response.json()
        assert "access_token" in data
        assert "refresh_token" in data


@pytest.mark.asyncio
class TestGuestAuth:
    """Tests for guest authentication."""

    async def test_guest_session_creation(self, client: AsyncClient):
        """Guest login creates temporary user and returns tokens."""
        response = await client.post("/api/v1/auth/guest")
        assert response.status_code == 200
        data = response.json()
        assert "access_token" in data
        assert data["is_guest"] is True
