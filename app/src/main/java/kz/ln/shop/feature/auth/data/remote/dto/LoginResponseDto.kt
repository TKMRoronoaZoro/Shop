package kz.ln.shop.feature.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val id: Int,
    val username: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val image: String
)