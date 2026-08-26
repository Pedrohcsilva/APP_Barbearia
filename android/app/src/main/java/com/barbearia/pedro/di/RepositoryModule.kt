package com.barbearia.pedro.di

import com.barbearia.pedro.data.repository.AppointmentRepositoryImpl
import com.barbearia.pedro.data.repository.AuthRepositoryImpl
import com.barbearia.pedro.data.repository.ClientRepositoryImpl
import com.barbearia.pedro.data.repository.ServiceRepositoryImpl
import com.barbearia.pedro.domain.repository.AppointmentRepository
import com.barbearia.pedro.domain.repository.AuthRepository
import com.barbearia.pedro.domain.repository.ClientRepository
import com.barbearia.pedro.domain.repository.ServiceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindServiceRepository(
        serviceRepositoryImpl: ServiceRepositoryImpl
    ): ServiceRepository

    @Binds
    @Singleton
    abstract fun bindClientRepository(
        clientRepositoryImpl: ClientRepositoryImpl
    ): ClientRepository

    @Binds
    @Singleton
    abstract fun bindAppointmentRepository(
        appointmentRepositoryImpl: AppointmentRepositoryImpl
    ): AppointmentRepository
}
