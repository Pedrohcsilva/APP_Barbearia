package com.barbearia.pedro.domain.usecase

import com.barbearia.pedro.domain.model.User
import com.barbearia.pedro.domain.repository.AuthRepository
import com.barbearia.pedro.domain.util.Resource
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeAuthRepository : AuthRepository {
    var shouldReturnError = false
    var errorResponse = "Erro inesperado"
    var fakeUser = User(
        id = "123",
        name = "Pedro Barbeiro",
        email = "pedro@barbearia.com",
        isActive = true,
        createdAt = "2026-08-25T00:00:00Z",
        updatedAt = "2026-08-25T00:00:00Z"
    )

    override suspend fun login(email: String, password: String): Resource<User> {
        return if (shouldReturnError) {
            Resource.Error(errorResponse)
        } else {
            Resource.Success(fakeUser)
        }
    }

    override suspend fun loginWithPhone(phone: String, password: String): Resource<User> {
        return if (shouldReturnError) {
            Resource.Error(errorResponse)
        } else {
            Resource.Success(fakeUser)
        }
    }

    override suspend fun registerWithPhone(name: String, phone: String, password: String): Resource<User> {
        return if (shouldReturnError) {
            Resource.Error(errorResponse)
        } else {
            Resource.Success(fakeUser)
        }
    }

    override suspend fun loginAsGuest(): Resource<User> {
        return if (shouldReturnError) {
            Resource.Error(errorResponse)
        } else {
            Resource.Success(fakeUser.copy(isGuest = true))
        }
    }

    override fun getCurrentUser() = flowOf(Resource.Success(fakeUser))
    override suspend fun logout() = Resource.Success(Unit)
    override suspend fun isLoggedIn() = true
    override suspend fun refreshToken() = Resource.Success(Unit)
}

class LoginUseCaseTest {

    private lateinit var fakeRepository: FakeAuthRepository
    private lateinit var loginUseCase: LoginUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeAuthRepository()
        loginUseCase = LoginUseCase(fakeRepository)
    }

    @Test
    fun emptyEmailReturnsError() = runTest {
        val result = loginUseCase("", "admin123")
        assertTrue(result is Resource.Error)
        assertEquals("O e-mail não pode estar vazio.", (result as Resource.Error).message)
    }

    @Test
    fun invalidEmailWithoutAtReturnsError() = runTest {
        val result = loginUseCase("emailinvalido", "admin123")
        assertTrue(result is Resource.Error)
        assertEquals("Por favor, insira um e-mail válido.", (result as Resource.Error).message)
    }

    @Test
    fun emptyPasswordReturnsError() = runTest {
        val result = loginUseCase("pedro@barbearia.com", "")
        assertTrue(result is Resource.Error)
        assertEquals("A senha não pode estar vazia.", (result as Resource.Error).message)
    }

    @Test
    fun shortPasswordReturnsError() = runTest {
        val result = loginUseCase("pedro@barbearia.com", "123")
        assertTrue(result is Resource.Error)
        assertEquals("A senha deve ter pelo menos 6 caracteres.", (result as Resource.Error).message)
    }

    @Test
    fun validCredentialsReturnsSuccessWithUser() = runTest {
        val result = loginUseCase("pedro@barbearia.com", "admin123")
        assertTrue(result is Resource.Success)
        assertEquals("Pedro Barbeiro", (result as Resource.Success).data.name)
    }
}
