package kz.ln.shop.feature.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RefreshRequestDto(
    val refreshToken: String,
    val expiresInMins: Int
)

@Serializable
data class RefreshResponseDto(
    val accessToken: String,
    val refreshToken: String
)