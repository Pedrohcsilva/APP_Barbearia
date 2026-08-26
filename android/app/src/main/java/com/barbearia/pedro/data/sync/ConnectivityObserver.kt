package com.barbearia.pedro.data.sync

import kotlinx.coroutines.flow.Flow

interface ConnectivityObserver {
    enum class Status {
        Available,
        Unavailable,
        Losing,
        Lost
    }

    fun observe(): Flow<Status>
}
