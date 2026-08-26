"""Tests for Client management endpoints and RBAC."""

import pytest
from httpx import AsyncClient

from app.models.user import User


@pytest.mark.asyncio
class TestClients:

    async def test_create_and_search_clients(
        self, client: AsyncClient, barber_user: tuple[User, dict[str, str]]
    ):
        _, headers = barber_user

        # 1. Create Client
        create_resp = await client.post(
            "/api/v1/clients",
            headers=headers,
            json={
                "name": "Carlos Silva",
                "phone": "11988887777",
                "email": "carlos@gmail.com",
            },
        )
        assert create_resp.status_code == 201
        data = create_resp.json()
        assert data["name"] == "Carlos Silva"
        assert data["phone"] == "11988887777"

        # 2. Search client by name
        search_resp = await client.get("/api/v1/clients?search=Carlos", headers=headers)
        assert search_resp.status_code == 200
        clients = search_resp.json()
        assert len(clients) >= 1
        assert clients[0]["name"] == "Carlos Silva"

    async def test_client_cannot_list_all_clients(self, client: AsyncClient):
        # Register a client
        await client.post(
            "/api/v1/auth/register",
            json={"name": "Cliente Privado", "email": "privado@barbearia.com", "password": "password123"},
        )
        login_resp = await client.post(
            "/api/v1/auth/login",
            json={"email": "privado@barbearia.com", "password": "password123"},
        )
        client_token = login_resp.json()["access_token"]
        client_headers = {"Authorization": f"Bearer {client_token}"}

        # Attempt to list all clients -> 403 Forbidden
        resp = await client.get("/api/v1/clients", headers=client_headers)
        assert resp.status_code == 403
