package kz.ln.shop.feature.auth.data.remote

import kz.ln.shop.feature.auth.data.remote.dto.RefreshRequestDto
import kz.ln.shop.feature.auth.data.remote.dto.RefreshResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface RefreshApi{
    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequestDto): RefreshResponseDto
}