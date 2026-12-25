package kz.ln.shop.feature.catalog.data.mapper

import kz.ln.shop.feature.catalog.data.local.ProductEntity
import kz.ln.shop.feature.catalog.data.remote.dto.ProductDto
import kz.ln.shop.feature.catalog.domain.model.Product

fun ProductDto.toEntity(orderIndex: Int, cachedAt: Long): ProductEntity = ProductEntity(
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
    isInStock = stock > 0,
    orderIndex = orderIndex,
    cachedAt = cachedAt
)

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    title = title,
    description = description,
    price = price,
    discountPercent = discountPercent,
    category = category,
    brand = brand,
    rating = rating,
    thumbnailUrl = thumbnailUrl,
    imageUrls = imageUrls,
    isInStock = isInStock
)