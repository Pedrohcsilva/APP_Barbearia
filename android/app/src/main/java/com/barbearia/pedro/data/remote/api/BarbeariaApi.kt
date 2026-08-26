package com.barbearia.pedro.data.remote.api

import com.barbearia.pedro.data.remote.dto.AppointmentCreateDto
import com.barbearia.pedro.data.remote.dto.AppointmentResponseDto
import com.barbearia.pedro.data.remote.dto.AppointmentStatusUpdateDto
import com.barbearia.pedro.data.remote.dto.ClientCreateDto
import com.barbearia.pedro.data.remote.dto.ClientResponseDto
import com.barbearia.pedro.data.remote.dto.LoginRequestDto
import com.barbearia.pedro.data.remote.dto.PhoneLoginRequestDto
import com.barbearia.pedro.data.remote.dto.PhoneRegisterRequestDto
import com.barbearia.pedro.data.remote.dto.RefreshTokenRequestDto
import com.barbearia.pedro.data.remote.dto.ServiceCreateDto
import com.barbearia.pedro.data.remote.dto.ServiceResponseDto
import com.barbearia.pedro.data.remote.dto.TimeSlotDto
import com.barbearia.pedro.data.remote.dto.TokenResponseDto
import com.barbearia.pedro.data.remote.dto.UserResponseDto
import com.barbearia.pedro.data.remote.dto.UserUpdateDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface BarbeariaApi {

    // Auth - Email
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<TokenResponseDto>

    // Auth - Phone
    @POST("api/v1/auth/login-phone")
    suspend fun loginWithPhone(@Body request: PhoneLoginRequestDto): Response<TokenResponseDto>

    // Auth - Phone Register
    @POST("api/v1/auth/register-phone")
    suspend fun registerWithPhone(@Body request: PhoneRegisterRequestDto): Response<UserResponseDto>

    // Auth - Guest
    @POST("api/v1/auth/guest")
    suspend fun loginAsGuest(): Response<TokenResponseDto>

    // Auth - Refresh
    @POST("api/v1/auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequestDto): Response<TokenResponseDto>

    // Auth - Profile
    @GET("api/v1/auth/me")
    suspend fun getMe(): Response<UserResponseDto>

    // Users - Update Profile
    @PATCH("api/v1/users/me")
    suspend fun updateProfile(@Body request: UserUpdateDto): Response<UserResponseDto>

    // Services
    @GET("api/v1/services")
    suspend fun getServices(@Query("active_only") activeOnly: Boolean = true): Response<List<ServiceResponseDto>>

    @POST("api/v1/services")
    suspend fun createService(@Body request: ServiceCreateDto): Response<ServiceResponseDto>

    // Clients
    @GET("api/v1/clients")
    suspend fun getClients(
        @Query("search") search: String? = null,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0
    ): Response<List<ClientResponseDto>>

    @POST("api/v1/clients")
    suspend fun createClient(@Body request: ClientCreateDto): Response<ClientResponseDto>

    // Appointments
    @GET("api/v1/appointments")
    suspend fun getAppointments(@Query("date") date: String): Response<List<AppointmentResponseDto>>

    @GET("api/v1/appointments/available-slots")
    suspend fun getAvailableSlots(
        @Query("date") date: String,
        @Query("duration_minutes") durationMinutes: Int = 30,
        @Query("barber_id") barberId: String? = null
    ): Response<List<TimeSlotDto>>

    @POST("api/v1/appointments")
    suspend fun createAppointment(@Body request: AppointmentCreateDto): Response<AppointmentResponseDto>

    @PATCH("api/v1/appointments/{id}/status")
    suspend fun updateAppointmentStatus(
        @Path("id") id: String,
        @Body request: AppointmentStatusUpdateDto
    ): Response<AppointmentResponseDto>
}
