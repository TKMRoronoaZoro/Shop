package kz.ln.shop.feature.cart.domain.model

data class CartItem(
    val productId: Int,
    val title: String,
    val unitPrice: Double,
    val thumbnailUrl: String,
    val quantity: Int,
){
    val total: Double
        get() = Math.round(unitPrice * quantity * 100) / 100.0
}