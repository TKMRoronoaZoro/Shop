package kz.ln.shop.feature.auth.data.mapper

import kz.ln.shop.feature.auth.data.remote.dto.UserDto
import kz.ln.shop.feature.auth.domain.model.User

fun UserDto.toDomain(): User = User(
    id = id,
    fullName = "$firstName $lastName",
    username = username,
    email = email,
    avatarUrl = image
)