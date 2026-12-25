package kz.ln.shop.feature.favorites.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: Int,
    val title: String,
    val price: Double,
    val discountPercent: Double,
    val rating: Double,
    val thumbnailUrl: String,
    val isInStock: Boolean,
    val addedAt: Long = System.currentTimeMillis()
)
