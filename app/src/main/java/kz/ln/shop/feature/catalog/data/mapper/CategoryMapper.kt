package kz.ln.shop.feature.catalog.data.mapper

import kz.ln.shop.feature.catalog.data.remote.dto.CategoryDto
import kz.ln.shop.feature.catalog.domain.model.Category

fun CategoryDto.toDomain(): Category = Category(
    slug = slug,
    name = name
)