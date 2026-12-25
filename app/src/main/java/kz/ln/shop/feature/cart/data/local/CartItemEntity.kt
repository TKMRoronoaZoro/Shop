package kz.ln.shop.feature.cart.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Int,
    val title: String,
    val unitPrice: Double,
    val thumbnailUrl: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

