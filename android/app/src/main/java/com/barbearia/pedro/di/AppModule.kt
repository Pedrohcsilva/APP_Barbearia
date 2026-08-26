package com.barbearia.pedro.di

import android.content.Context
import com.barbearia.pedro.data.auth.SecureTokenManager
import com.barbearia.pedro.data.auth.TokenManager
import com.barbearia.pedro.data.sync.ConnectivityObserver
import com.barbearia.pedro.data.sync.NetworkConnectivityObserver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideTokenManager(
        @ApplicationContext context: Context
    ): TokenManager {
        return SecureTokenManager(context)
    }

    @Provides
    @Singleton
    fun provideConnectivityObserver(
        @ApplicationContext context: Context
    ): ConnectivityObserver {
        return NetworkConnectivityObserver(context)
    }
}
