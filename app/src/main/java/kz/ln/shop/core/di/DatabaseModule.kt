package kz.ln.shop.core.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kz.ln.shop.core.database.MIGRATION_1_2
import kz.ln.shop.core.database.MIGRATION_2_3
import kz.ln.shop.core.database.MIGRATION_3_4
import kz.ln.shop.core.database.ShopDatabase
import kz.ln.shop.feature.cart.data.local.CartDao
import kz.ln.shop.feature.checkout.data.local.OrderDao
import kz.ln.shop.feature.favorites.data.local.FavoriteDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ShopDatabase =
        Room.databaseBuilder(context, ShopDatabase::class.java, "shop.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .build()

    @Provides
    fun provideCartDao(database: ShopDatabase): CartDao = database.cartDao()

    @Provides
    fun provideFavoriteDao(database: ShopDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun provideOrderDao(database: ShopDatabase): OrderDao = database.orderDao()
}