package kz.ln.shop.feature.auth.data.remote

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kz.ln.shop.feature.auth.data.TOKEN_LIFETIME_MINUTES
import kz.ln.shop.feature.auth.data.local.TokenStorage
import kz.ln.shop.feature.auth.data.remote.dto.RefreshRequestDto
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenStorage: TokenStorage,
    private val refreshApi: RefreshApi
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Защита от бесконечного цикла: уже пробовали дважды, сдаёмся
        if (responseCount(response) > 2) return null

        synchronized(lock) {
            val requestToken = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
            val currentToken = runBlocking { tokenStorage.accessToken.first() }

            // Пока мы ждали очереди, другой запрос уже обновил токен
            if (currentToken != null && currentToken != requestToken) {
                return response.request.withToken(currentToken)
            }

            val refreshToken = runBlocking { tokenStorage.refreshToken.first() }
            if (refreshToken == null) {
                runBlocking { tokenStorage.clear() }
                return null
            }

            val tokens = try {
                runBlocking {
                    refreshApi.refresh(
                        RefreshRequestDto(refreshToken, TOKEN_LIFETIME_MINUTES)
                    )
                }
            } catch (e: HttpException) {
                // Сервер отверг refresh-токен: сессия окончена
                runBlocking { tokenStorage.clear() }
                return null
            } catch (e: Exception) {
                // Нет сети или иная проблема: пользователя не выкидываем
                return null
            }

            runBlocking {
                tokenStorage.saveTokens(tokens.accessToken, tokens.refreshToken)
            }
            return response.request.withToken(tokens.accessToken)
        }
    }

    private fun Request.withToken(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}