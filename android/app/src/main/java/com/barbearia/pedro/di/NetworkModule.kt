package com.barbearia.pedro.di

import com.barbearia.pedro.BuildConfig
import com.barbearia.pedro.data.auth.TokenManager
import com.barbearia.pedro.data.remote.api.ApiConstants
import com.barbearia.pedro.data.remote.api.BarbeariaApi
import com.barbearia.pedro.data.remote.interceptor.AuthAuthenticator
import com.barbearia.pedro.data.remote.interceptor.AuthInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideAuthInterceptor(tokenManager: TokenManager): AuthInterceptor {
        return AuthInterceptor(tokenManager)
    }

    @Provides
    @Singleton
    fun provideAuthAuthenticator(tokenManager: TokenManager): AuthAuthenticator {
        return AuthAuthenticator(tokenManager)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        authAuthenticator: AuthAuthenticator
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val builder = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator(authAuthenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)

        // Certificate Pinning: Add real SHA-256 pin when production SSL certificate is available
        // if (!BuildConfig.DEBUG) {
        //     val certificatePinner = CertificatePinner.Builder()
        //         .add("api.barbearia.com", "sha256/<REAL_CERTIFICATE_HASH>")
        //         .build()
        //     builder.certificatePinner(certificatePinner)
        // }

        return builder.build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideBarbeariaApi(retrofit: Retrofit): BarbeariaApi {
        return retrofit.create(BarbeariaApi::class.java)
    }
}
