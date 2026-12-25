package kz.ln.shop.feature.auth.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kz.ln.shop.feature.auth.data.TOKEN_LIFETIME_MINUTES
import kz.ln.shop.feature.auth.data.local.TokenStorage
import kz.ln.shop.feature.auth.data.mapper.toDomain
import kz.ln.shop.feature.auth.data.remote.AuthApi
import kz.ln.shop.feature.auth.data.remote.dto.LoginRequestDto
import kz.ln.shop.feature.auth.domain.model.User
import kz.ln.shop.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenStorage: TokenStorage
) : AuthRepository {

    override val isLoggedIn: Flow<Boolean> =
        tokenStorage.accessToken.map { it != null }

    override suspend fun login(username: String, password: String): Result<Unit> =
        runCatching {
            val response = api.login(
                LoginRequestDto(username, password, TOKEN_LIFETIME_MINUTES)
            )
            tokenStorage.saveTokens(response.accessToken,response.refreshToken)
        }
    override suspend fun getCurrentUser(): Result<User> =
        runCatching { api.getMe().toDomain() }
    override suspend fun logout() {
        tokenStorage.clear()
    }
}