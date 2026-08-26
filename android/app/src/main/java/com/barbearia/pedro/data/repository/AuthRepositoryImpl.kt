package com.barbearia.pedro.data.repository

import com.barbearia.pedro.data.auth.TokenManager
import com.barbearia.pedro.data.local.dao.UserDao
import com.barbearia.pedro.data.mapper.toDomain
import com.barbearia.pedro.data.mapper.toEntity
import com.barbearia.pedro.data.remote.api.BarbeariaApi
import com.barbearia.pedro.data.remote.dto.LoginRequestDto
import com.barbearia.pedro.data.remote.dto.PhoneLoginRequestDto
import com.barbearia.pedro.data.remote.dto.PhoneRegisterRequestDto
import com.barbearia.pedro.data.remote.dto.RefreshTokenRequestDto
import com.barbearia.pedro.domain.model.User
import com.barbearia.pedro.domain.repository.AuthRepository
import com.barbearia.pedro.domain.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: BarbeariaApi,
    private val userDao: UserDao,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun login(email: String, password: String): Resource<User> {
        return try {
            val response = api.login(LoginRequestDto(email = email, password = password))
            if (response.isSuccessful && response.body() != null) {
                val tokenDto = response.body()!!
                tokenManager.saveAccessToken(tokenDto.accessToken)
                tokenManager.saveRefreshToken(tokenDto.refreshToken)

                val userResponse = api.getMe()
                if (userResponse.isSuccessful && userResponse.body() != null) {
                    val userDto = userResponse.body()!!
                    userDao.insertUser(userDto.toEntity())
                    Resource.Success(userDto.toDomain())
                } else {
                    Resource.Error("Falha ao carregar informações do usuário.")
                }
            } else {
                val errorMessage = when (response.code()) {
                    401 -> "Credenciais inválidas. Verifique seu e-mail e senha."
                    422 -> "Dados de login inválidos."
                    else -> "Erro ao realizar login (${response.code()})."
                }
                Resource.Error(errorMessage)
            }
        } catch (e: Exception) {
            Resource.Error("Não foi possível conectar ao servidor. Verifique sua conexão.", e)
        }
    }

    override suspend fun loginWithPhone(phone: String, password: String): Resource<User> {
        return try {
            val response = api.loginWithPhone(PhoneLoginRequestDto(phone = phone, password = password))
            if (response.isSuccessful && response.body() != null) {
                val tokenDto = response.body()!!
                tokenManager.saveAccessToken(tokenDto.accessToken)
                tokenManager.saveRefreshToken(tokenDto.refreshToken)

                val userResponse = api.getMe()
                if (userResponse.isSuccessful && userResponse.body() != null) {
                    val userDto = userResponse.body()!!
                    userDao.insertUser(userDto.toEntity())
                    Resource.Success(userDto.toDomain())
                } else {
                    Resource.Error("Falha ao carregar informações do usuário.")
                }
            } else {
                val errorMessage = when (response.code()) {
                    401 -> "Credenciais inválidas. Verifique seu celular e senha."
                    422 -> "Dados de login inválidos."
                    else -> "Erro ao realizar login (${response.code()})."
                }
                Resource.Error(errorMessage)
            }
        } catch (e: Exception) {
            Resource.Error("Não foi possível conectar ao servidor. Verifique sua conexão.", e)
        }
    }

    override suspend fun registerWithPhone(name: String, phone: String, password: String): Resource<User> {
        return try {
            val response = api.registerWithPhone(PhoneRegisterRequestDto(name = name, phone = phone, password = password))
            if (response.isSuccessful && response.body() != null) {
                // After registration, automatically log in
                return loginWithPhone(phone, password)
            } else {
                val errorMessage = when (response.code()) {
                    409 -> "Este número de celular já está cadastrado."
                    422 -> "Dados inválidos. Verifique o número e a senha."
                    else -> "Erro ao cadastrar (${response.code()})."
                }
                Resource.Error(errorMessage)
            }
        } catch (e: Exception) {
            Resource.Error("Não foi possível conectar ao servidor. Verifique sua conexão.", e)
        }
    }

    override suspend fun loginAsGuest(): Resource<User> {
        return try {
            val response = api.loginAsGuest()
            if (response.isSuccessful && response.body() != null) {
                val tokenDto = response.body()!!
                tokenManager.saveAccessToken(tokenDto.accessToken)
                tokenManager.saveRefreshToken(tokenDto.refreshToken)

                // Fetch and persist the guest user profile from the server
                val userResponse = api.getMe()
                if (userResponse.isSuccessful && userResponse.body() != null) {
                    val userDto = userResponse.body()!!
                    userDao.insertUser(userDto.toEntity())
                    Resource.Success(userDto.toDomain())
                } else {
                    // Fallback: create a local guest representation
                    val guestUser = User(
                        id = "guest",
                        name = "Convidado",
                        role = "GUEST",
                        isGuest = true
                    )
                    userDao.insertUser(guestUser.toEntity())
                    Resource.Success(guestUser)
                }
            } else {
                Resource.Error("Erro ao entrar como convidado.")
            }
        } catch (e: Exception) {
            Resource.Error("Não foi possível conectar ao servidor. Verifique sua conexão.", e)
        }
    }

    override fun getCurrentUser(): Flow<Resource<User>> = flow {
        emit(Resource.Loading)

        val cachedUser = userDao.getCurrentUser()
        if (cachedUser != null) {
            emit(Resource.Success(cachedUser.toDomain()))
        }

        try {
            val response = api.getMe()
            if (response.isSuccessful && response.body() != null) {
                val freshUserDto = response.body()!!
                userDao.insertUser(freshUserDto.toEntity())
                emit(Resource.Success(freshUserDto.toDomain()))
            } else if (cachedUser == null) {
                emit(Resource.Error("Sessão expirada ou usuário não encontrado."))
            }
        } catch (e: Exception) {
            if (cachedUser == null) {
                emit(Resource.Error("Sem conexão com a internet.", e))
            }
        }
    }

    override suspend fun logout(): Resource<Unit> {
        return try {
            tokenManager.clearTokens()
            userDao.clearUsers()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Erro ao encerrar sessão.", e)
        }
    }

    override suspend fun isLoggedIn(): Boolean {
        return tokenManager.isLoggedIn()
    }

    override suspend fun updateProfile(name: String?, phone: String?, email: String?): Resource<User> {
        return try {
            val response = api.updateProfile(
                com.barbearia.pedro.data.remote.dto.UserUpdateDto(
                    name = name,
                    phone = phone,
                    email = email
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val userDto = response.body()!!
                userDao.insertUser(userDto.toEntity())
                Resource.Success(userDto.toDomain())
            } else {
                Resource.Error("Falha ao atualizar perfil (${response.code()}).")
            }
        } catch (e: Exception) {
            Resource.Error("Não foi possível conectar ao servidor.", e)
        }
    }

    override suspend fun refreshToken(): Resource<Unit> {
        return try {
            val refreshToken = tokenManager.getRefreshToken()
                ?: return Resource.Error("Nenhum refresh token disponível.")

            val response = api.refreshToken(RefreshTokenRequestDto(refreshToken))
            if (response.isSuccessful && response.body() != null) {
                val tokenDto = response.body()!!
                tokenManager.saveAccessToken(tokenDto.accessToken)
                tokenManager.saveRefreshToken(tokenDto.refreshToken)
                Resource.Success(Unit)
            } else {
                tokenManager.clearTokens()
                userDao.clearUsers()
                Resource.Error("Sessão expirada.")
            }
        } catch (e: Exception) {
            Resource.Error("Falha ao renovar token.", e)
        }
    }
}
