package kz.ln.shop.feature.auth.domain.model

data class User(
    val id: Int,
    val fullName: String,
    val username: String,
    val email: String,
    val avatarUrl: String
)