package com.barbearia.pedro.data.repository

import com.barbearia.pedro.data.local.dao.ClientDao
import com.barbearia.pedro.data.local.entity.ClientEntity
import com.barbearia.pedro.data.remote.api.BarbeariaApi
import com.barbearia.pedro.data.remote.dto.ClientCreateDto
import com.barbearia.pedro.domain.model.Client
import com.barbearia.pedro.domain.repository.ClientRepository
import com.barbearia.pedro.domain.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClientRepositoryImpl @Inject constructor(
    private val api: BarbeariaApi,
    private val clientDao: ClientDao
) : ClientRepository {

    override fun getClients(query: String?): Flow<Resource<List<Client>>> = flow {
        emit(Resource.Loading)

        try {
            val response = api.getClients(search = query)
            if (response.isSuccessful && response.body() != null) {
                val entities = response.body()!!.map {
                    ClientEntity(
                        id = it.id,
                        name = it.name,
                        phone = it.phone,
                        email = it.email,
                        createdAt = it.createdAt,
                        updatedAt = it.updatedAt
                    )
                }
                clientDao.insertClients(entities)
            }
        } catch (_: Exception) {}

        val flowSource = if (query.isNullOrBlank()) {
            clientDao.getAllClientsFlow()
        } else {
            clientDao.searchClientsFlow(query)
        }

        flowSource.collect { cached ->
            val domainList = cached.map {
                Client(
                    id = it.id,
                    name = it.name,
                    phone = it.phone,
                    email = it.email
                )
            }
            emit(Resource.Success(domainList))
        }
    }

    override suspend fun createClient(
        name: String,
        phone: String,
        email: String?
    ): Resource<Client> {
        return try {
            val response = api.createClient(ClientCreateDto(name = name, phone = phone, email = email))
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                clientDao.insertClient(
                    ClientEntity(
                        id = dto.id,
                        name = dto.name,
                        phone = dto.phone,
                        email = dto.email,
                        createdAt = dto.createdAt,
                        updatedAt = dto.updatedAt
                    )
                )
                Resource.Success(Client(id = dto.id, name = dto.name, phone = dto.phone, email = dto.email))
            } else {
                Resource.Error("Erro ao cadastrar cliente.")
            }
        } catch (e: Exception) {
            Resource.Error("Falha de conexão ao cadastrar cliente.", e)
        }
    }
}
