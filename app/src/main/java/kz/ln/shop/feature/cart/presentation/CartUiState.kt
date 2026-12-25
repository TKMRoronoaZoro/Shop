package kz.ln.shop.feature.cart.presentation

import kz.ln.shop.feature.cart.domain.model.CartItem

data class CartUiState(
    val items : List<CartItem> = emptyList(),
    val total: Double = 0.0,
    val itemCount: Int = 0,
)