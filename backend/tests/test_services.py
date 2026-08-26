"""Tests for Service catalog management endpoints and RBAC."""

import pytest
from httpx import AsyncClient

from app.models.user import User


@pytest.mark.asyncio
class TestServices:

    async def test_create_and_list_services(
        self, client: AsyncClient, barber_user: tuple[User, dict[str, str]]
    ):
        _, headers = barber_user

        # 1. Create service (as barber)
        create_resp = await client.post(
            "/api/v1/services",
            headers=headers,
            json={
                "name": "Barba Terapia",
                "description": "Toalha quente e massagem facial",
                "duration_minutes": 45,
                "price": 60.0,
                "is_active": True,
            },
        )
        assert create_resp.status_code == 201
        data = create_resp.json()
        assert data["name"] == "Barba Terapia"
        assert data["price"] == 60.0
        assert data["duration_minutes"] == 45

        # 2. List services (public)
        list_resp = await client.get("/api/v1/services")
        assert list_resp.status_code == 200
        services = list_resp.json()
        assert len(services) >= 1
        assert any(s["name"] == "Barba Terapia" for s in services)

    async def test_client_cannot_create_service(self, client: AsyncClient):
        # Register a client
        await client.post(
            "/api/v1/auth/register",
            json={"name": "Cliente Comum", "email": "cliente@barbearia.com", "password": "password123"},
        )
        login_resp = await client.post(
            "/api/v1/auth/login",
            json={"email": "cliente@barbearia.com", "password": "password123"},
        )
        client_token = login_resp.json()["access_token"]
        client_headers = {"Authorization": f"Bearer {client_token}"}

        # Attempt to create service -> Should return 403 Forbidden
        resp = await client.post(
            "/api/v1/services",
            headers=client_headers,
            json={"name": "Hack Service", "duration_minutes": 30, "price": 10.0},
        )
        assert resp.status_code == 403
