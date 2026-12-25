package kz.ln.shop.feature.favorites.data.mapper

import kz.ln.shop.feature.catalog.domain.model.Product
import kz.ln.shop.feature.favorites.data.local.FavoriteEntity

fun Product.toFavoriteEntity(): FavoriteEntity = FavoriteEntity(
    productId = id,
    title = title,
    price = price,
    discountPercent = discountPercent,
    rating = rating,
    thumbnailUrl = thumbnailUrl,
    isInStock = isInStock
)

fun FavoriteEntity.toProduct(): Product = Product(
    id = productId,
    title = title,
    description = "",
    price = price,
    discountPercent = discountPercent,
    category = "",
    brand = null,
    rating = rating,
    thumbnailUrl = thumbnailUrl,
    imageUrls = listOf(thumbnailUrl),
    isInStock = isInStock
)