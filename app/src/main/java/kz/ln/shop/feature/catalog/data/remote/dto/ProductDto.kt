package kz.ln.shop.feature.catalog.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val id: Int,
    val title: String,
    val description: String,
    val price: Double,
    val discountPercentage: Double,
    val category: String,
    val brand: String? = null,
    val stock: Int,
    val rating: Double,
    val thumbnail: String,
    val images: List<String>

)