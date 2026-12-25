package kz.ln.shop.feature.favorites.data.local


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    abstract fun observeAll(): Flow<List<FavoriteEntity>>

    @Query("SELECT productId FROM favorites")
    abstract fun observeIds(): Flow<List<Int>>

    @Query("SELECT COUNT(*) FROM favorites WHERE productId = :productId")
    abstract suspend fun count(productId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(item: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE productId = :productId")
    abstract suspend fun delete(productId: Int)

    @Transaction
    open suspend fun toggle(item: FavoriteEntity) {
        if (count(item.productId) > 0) {
            delete(item.productId)
        } else {
            insert(item)
        }
    }
}