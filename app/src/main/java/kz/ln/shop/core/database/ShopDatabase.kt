package kz.ln.shop.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kz.ln.shop.feature.cart.data.local.CartDao
import kz.ln.shop.feature.cart.data.local.CartItemEntity
import kz.ln.shop.feature.catalog.data.local.ProductDao
import kz.ln.shop.feature.catalog.data.local.ProductEntity
import kz.ln.shop.feature.checkout.data.local.OrderDao
import kz.ln.shop.feature.checkout.data.local.OrderEntity
import kz.ln.shop.feature.checkout.data.local.OrderItemEntity
import kz.ln.shop.feature.favorites.data.local.FavoriteDao
import kz.ln.shop.feature.favorites.data.local.FavoriteEntity

@Database(
    entities = [
        CartItemEntity::class, FavoriteEntity::class, ProductEntity::class,
        OrderEntity::class, OrderItemEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ShopDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun productDao(): ProductDao
    abstract fun orderDao(): OrderDao
}