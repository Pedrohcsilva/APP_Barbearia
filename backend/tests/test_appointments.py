"""Concurrency and business logic tests for Appointment booking (Double-Booking prevention)."""

from datetime import datetime, timezone
import pytest
from httpx import AsyncClient

from app.models.user import User


@pytest.mark.asyncio
class TestAppointmentsAndConcurrency:

    async def test_double_booking_prevention(
        self, client: AsyncClient, barber_user: tuple[User, dict[str, str]]
    ):
        barber, headers = barber_user
        barber_id = str(barber.id)

        # 1. Create a service (30 min duration)
        service_resp = await client.post(
            "/api/v1/services",
            headers=headers,
            json={"name": "Corte Concorrente", "duration_minutes": 30, "price": 45.0},
        )
        service_id = service_resp.json()["id"]

        start_time = datetime(2026, 9, 1, 14, 0, 0, tzinfo=timezone.utc).isoformat()

        # 2. First Booking: Cliente A -> 14:00
        booking_a = await client.post(
            "/api/v1/appointments",
            headers=headers,
            json={
                "barber_id": barber_id,
                "service_id": service_id,
                "client_name": "Cliente A",
                "client_phone": "11999990001",
                "start_time": start_time,
            },
        )
        assert booking_a.status_code == 201

        # 3. Simultaneous Booking: Cliente B -> 14:00 (Must be REJECTED with 409 Conflict)
        booking_b = await client.post(
            "/api/v1/appointments",
            headers=headers,
            json={
                "barber_id": barber_id,
                "service_id": service_id,
                "client_name": "Cliente B",
                "client_phone": "11999990002",
                "start_time": start_time,
            },
        )
        assert booking_b.status_code == 409
        assert "conflitante" in booking_b.json()["detail"].lower()

        # 4. Overlapping Booking: Cliente C -> 14:15 (Within the 30 min window, must be REJECTED with 409)
        overlap_time = datetime(2026, 9, 1, 14, 15, 0, tzinfo=timezone.utc).isoformat()
        booking_c = await client.post(
            "/api/v1/appointments",
            headers=headers,
            json={
                "barber_id": barber_id,
                "service_id": service_id,
                "client_name": "Cliente C",
                "client_phone": "11999990003",
                "start_time": overlap_time,
            },
        )
        assert booking_c.status_code == 409

        # 5. Non-overlapping Booking: Cliente D -> 14:30 (After 30 min slot, must SUCCEED with 201)
        next_slot_time = datetime(2026, 9, 1, 14, 30, 0, tzinfo=timezone.utc).isoformat()
        booking_d = await client.post(
            "/api/v1/appointments",
            headers=headers,
            json={
                "barber_id": barber_id,
                "service_id": service_id,
                "client_name": "Cliente D",
                "client_phone": "11999990004",
                "start_time": next_slot_time,
            },
        )
        assert booking_d.status_code == 201
