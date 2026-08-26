package com.barbearia.pedro.domain.repository

import com.barbearia.pedro.domain.model.Service
import com.barbearia.pedro.domain.util.Resource
import kotlinx.coroutines.flow.Flow

interface ServiceRepository {
    fun getServices(): Flow<Resource<List<Service>>>
    suspend fun createService(name: String, description: String?, durationMinutes: Int, price: Double): Resource<Service>
    suspend fun toggleServiceStatus(id: String, isActive: Boolean): Resource<Unit>
}
