package com.barbearia.pedro.data.repository

import com.barbearia.pedro.data.local.dao.ServiceDao
import com.barbearia.pedro.data.local.entity.ServiceEntity
import com.barbearia.pedro.data.remote.api.BarbeariaApi
import com.barbearia.pedro.data.remote.dto.ServiceCreateDto
import com.barbearia.pedro.domain.model.Service
import com.barbearia.pedro.domain.repository.ServiceRepository
import com.barbearia.pedro.domain.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServiceRepositoryImpl @Inject constructor(
    private val api: BarbeariaApi,
    private val serviceDao: ServiceDao
) : ServiceRepository {

    override fun getServices(): Flow<Resource<List<Service>>> = flow {
        emit(Resource.Loading)

        // Read from local cache first
        // Sync fresh from remote
        try {
            val response = api.getServices()
            if (response.isSuccessful && response.body() != null) {
                val entities = response.body()!!.map {
                    ServiceEntity(
                        id = it.id,
                        name = it.name,
                        description = it.description,
                        durationMinutes = it.durationMinutes,
                        price = it.price,
                        isActive = it.isActive,
                        updatedAt = it.updatedAt
                    )
                }
                serviceDao.insertServices(entities)
            }
        } catch (_: Exception) {}

        serviceDao.getActiveServicesFlow().collect { cached ->
            val domainList = cached.map {
                Service(
                    id = it.id,
                    name = it.name,
                    description = it.description,
                    durationMinutes = it.durationMinutes,
                    price = it.price,
                    isActive = it.isActive,
                    updatedAt = it.updatedAt
                )
            }
            emit(Resource.Success(domainList))
        }
    }

    override suspend fun createService(
        name: String,
        description: String?,
        durationMinutes: Int,
        price: Double
    ): Resource<Service> {
        return try {
            val response = api.createService(
                ServiceCreateDto(
                    name = name,
                    description = description,
                    durationMinutes = durationMinutes,
                    price = price
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                serviceDao.insertServices(listOf(
                    ServiceEntity(
                        id = dto.id,
                        name = dto.name,
                        description = dto.description,
                        durationMinutes = dto.durationMinutes,
                        price = dto.price,
                        isActive = dto.isActive,
                        updatedAt = dto.updatedAt
                    )
                ))
                Resource.Success(
                    Service(
                        id = dto.id,
                        name = dto.name,
                        description = dto.description,
                        durationMinutes = dto.durationMinutes,
                        price = dto.price,
                        isActive = dto.isActive
                    )
                )
            } else {
                Resource.Error("Erro ao criar serviço.")
            }
        } catch (e: Exception) {
            Resource.Error("Falha de conexão ao criar serviço.", e)
        }
    }

    override suspend fun toggleServiceStatus(id: String, isActive: Boolean): Resource<Unit> {
        return Resource.Success(Unit)
    }
}
