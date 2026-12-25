package kz.ln.shop.feature.catalog.data.mapper

import kz.ln.shop.feature.catalog.data.remote.dto.ProductDto
import kz.ln.shop.feature.catalog.domain.model.Product

fun ProductDto.toDomain(): Product = Product(
    id = id,
    title = title,
    description = description,
    price = price,
    discountPercent = discountPercentage,
    category = category,
    brand = brand,
    rating = rating,
    thumbnailUrl = thumbnail,
    imageUrls = images,
    isInStock = stock > 0
)

fun List<ProductDto>.toDomain(): List<Product> = map { it.toDomain() }