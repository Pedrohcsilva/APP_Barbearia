import uuid
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from app.models.service import Service


async def get_all_services(db: AsyncSession, active_only: bool = True) -> list[Service]:
    query = select(Service)
    if active_only:
        query = query.where(Service.is_active.is_(True))
    query = query.order_by(Service.name.asc())
    result = await db.execute(query)
    return list(result.scalars().all())


async def get_service_by_id(db: AsyncSession, service_id: uuid.UUID) -> Service | None:
    result = await db.execute(select(Service).where(Service.id == service_id))
    return result.scalars().first()


async def create_service(db: AsyncSession, service: Service) -> Service:
    db.add(service)
    await db.flush()
    await db.refresh(service)
    return service
