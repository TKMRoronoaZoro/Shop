package kz.ln.shop.navigation

import kotlinx.serialization.Serializable

@Serializable
data object Catalog

@Serializable
data object Cart

@Serializable
data object Profile

@Serializable
data class ProductDetails(val id: Int)

@Serializable
data object Favorites

@Serializable
data object Auth

@Serializable
data object Checkout

@Serializable
data class OrderSuccess(val orderId: Long)