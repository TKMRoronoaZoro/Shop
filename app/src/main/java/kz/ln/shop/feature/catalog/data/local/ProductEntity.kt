package kz.ln.shop.feature.catalog.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val price: Double,
    val discountPercent: Double,
    val category: String,
    val brand: String?,
    val rating: Double,
    val thumbnailUrl: String,
    val imageUrls: List<String>,
    val isInStock: Boolean,
    val orderIndex: Int,
    val cachedAt: Long
)