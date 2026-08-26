package com.barbearia.pedro.domain.repository

import com.barbearia.pedro.domain.model.Client
import com.barbearia.pedro.domain.util.Resource
import kotlinx.coroutines.flow.Flow

interface ClientRepository {
    fun getClients(query: String? = null): Flow<Resource<List<Client>>>
    suspend fun createClient(name: String, phone: String, email: String?): Resource<Client>
}
