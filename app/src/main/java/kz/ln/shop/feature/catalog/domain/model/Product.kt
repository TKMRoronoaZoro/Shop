package kz.ln.shop.feature.catalog.domain.model

data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val price: Double,
    val discountPercent: Double,
    val category: String,
    val brand: String?,
    val rating: Double,
    val thumbnailUrl: String,
    val imageUrls: List<String>,
    val isInStock: Boolean
) {
    val discountedPrice: Double
        get() = Math.round(price * (100 - discountPercent)) / 100.0

    val hasDiscount: Boolean
        get() = discountPercent > 0
}