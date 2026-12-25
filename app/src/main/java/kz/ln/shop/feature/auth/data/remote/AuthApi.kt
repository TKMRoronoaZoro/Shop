package kz.ln.shop.feature.auth.data.remote

import kz.ln.shop.feature.auth.data.remote.dto.LoginRequestDto
import kz.ln.shop.feature.auth.data.remote.dto.LoginResponseDto
import kz.ln.shop.feature.auth.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): LoginResponseDto

    @GET("auth/me")
    suspend fun getMe(): UserDto
}