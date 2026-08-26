import uuid
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from app.models.client import Client


async def get_clients(db: AsyncSession, search: str | None = None, limit: int = 50, offset: int = 0) -> list[Client]:
    query = select(Client)
    if search:
        query = query.where(Client.name.ilike(f"%{search}%") | Client.phone.ilike(f"%{search}%"))
    query = query.order_by(Client.name.asc()).limit(limit).offset(offset)
    result = await db.execute(query)
    return list(result.scalars().all())


async def get_client_by_id(db: AsyncSession, client_id: uuid.UUID) -> Client | None:
    result = await db.execute(select(Client).where(Client.id == client_id))
    return result.scalars().first()


async def get_client_by_phone(db: AsyncSession, phone: str) -> Client | None:
    result = await db.execute(select(Client).where(Client.phone == phone))
    return result.scalars().first()


async def create_client(db: AsyncSession, client: Client) -> Client:
    db.add(client)
    await db.flush()
    await db.refresh(client)
    return client
