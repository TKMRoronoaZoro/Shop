package kz.ln.shop.feature.auth.domain.repository

import kotlinx.coroutines.flow.Flow
import kz.ln.shop.feature.auth.domain.model.User

interface AuthRepository {
    val isLoggedIn: Flow<Boolean>
    suspend fun login(username: String, password: String): Result<Unit>
    suspend fun getCurrentUser(): Result<User>
    suspend fun logout()
}