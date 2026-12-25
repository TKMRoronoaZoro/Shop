package kz.ln.shop.feature.cart.data.mapper

import kz.ln.shop.feature.cart.data.local.CartItemEntity
import kz.ln.shop.feature.cart.domain.model.CartItem
import kz.ln.shop.feature.catalog.domain.model.Product

fun CartItemEntity.toDomain(): CartItem = CartItem(
    productId = productId,
    title = title,
    unitPrice = unitPrice,
    thumbnailUrl = thumbnailUrl,
    quantity = quantity
)

fun Product.toCartEntity(): CartItemEntity = CartItemEntity(
    productId = id,
    title = title,
    unitPrice = discountedPrice,
    thumbnailUrl = thumbnailUrl,
    quantity = 1
)