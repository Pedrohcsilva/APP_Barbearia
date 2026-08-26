"""Seed script to create the initial barber user.

Run inside the API container:
    docker-compose exec api python scripts/seed.py
"""

import asyncio
import os
import sys

# Add parent directory to path so we can import app modules
sys.path.insert(0, os.path.join(os.path.dirname(__file__), ".."))

from app.core.database import Base, async_session_factory, engine  # noqa: E402
from app.core.security import hash_password  # noqa: E402
from app.models.client import Client  # noqa: E402
from app.models.service import Service  # noqa: E402
from app.models.user import User  # noqa: E402
from app.repositories.user_repository import get_user_by_email  # noqa: E402


async def seed():
    """Create tables and initial barber user, services, and clients."""
    # Ensure all tables exist
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)

    async with async_session_factory() as session:
        existing = await get_user_by_email(session, "pedro@barbearia.com")
        if not existing:
            user = User(
                name="Pedro Barbeiro",
                email="pedro@barbearia.com",
                hashed_password=hash_password("admin123"),
                role="BARBER",
            )
            session.add(user)
            print("Barbeiro criado: Pedro Barbeiro (pedro@barbearia.com / admin123)")

        # Seed default services
        services = [
            Service(name="Corte Clássico na Tesoura", description="Corte personalizado com lavagem e finalização", duration_minutes=30, price=45.0),
            Service(name="Barba Terapia com Toalha Quente", description="Alinhamento com navalha, óleo hidratante e toalha quente", duration_minutes=30, price=35.0),
            Service(name="Combo Completo (Cabelo + Barba)", description="Corte completo e barba com tratamento especial", duration_minutes=60, price=70.0),
            Service(name="Acabamento / Pezinho", description="Alinhamento e contorno na navalha", duration_minutes=15, price=20.0),
        ]
        for s in services:
            session.add(s)

        # Seed sample clients
        clients = [
            Client(name="Marcos Vinícius", phone="11988880001", email="marcos@email.com"),
            Client(name="Lucas Oliveira", phone="11988880002", email="lucas@email.com"),
            Client(name="Rodrigo Santos", phone="11988880003", email="rodrigo@email.com"),
        ]
        for c in clients:
            session.add(c)

        await session.commit()
        print("Serviços e clientes de demonstração cadastrados com sucesso!")


if __name__ == "__main__":
    asyncio.run(seed())
