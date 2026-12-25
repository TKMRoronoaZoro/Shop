package kz.ln.shop.feature.cart.data.local


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import kz.ln.shop.feature.cart.data.local.CartItemEntity

@Dao
abstract class CartDao {
    @Query("SELECT * FROM cart_items ORDER BY addedAt")
    abstract fun observeAll(): Flow<List<CartItemEntity>>

    @Query("UPDATE cart_items SET quantity = quantity + 1 WHERE productId = :productId")
    abstract suspend fun incrementQuantity(productId: Int): Int

    @Query("UPDATE cart_items SET quantity = quantity - 1 WHERE productId = :productId AND quantity>1")
    abstract suspend fun decrementQuantity(productId: Int)

    @Query("DELETE FROM cart_items WHERE productId= :productId")
    abstract suspend fun delete(productId: Int)
    @Insert
    abstract suspend fun insert(item: CartItemEntity)

    @Transaction
    open suspend fun addOrIncrement(item: CartItemEntity) {
        val updatedRows = incrementQuantity(item.productId)
        if (updatedRows == 0) {
            insert(item)
        }
    }

    @Query("SELECT * FROM cart_items")
    abstract suspend fun getAll(): List<CartItemEntity>

    @Query("DELETE FROM cart_items")
    abstract suspend fun clear()
}