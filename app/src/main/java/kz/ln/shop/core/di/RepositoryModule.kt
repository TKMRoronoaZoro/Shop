package kz.ln.shop.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kz.ln.shop.feature.cart.data.repository.CartRepositoryImpl
import kz.ln.shop.feature.cart.domain.repository.CartRepository
import kz.ln.shop.feature.catalog.data.repository.ProductRepositoryImpl
import kz.ln.shop.feature.catalog.domain.repository.ProductRepository
import kz.ln.shop.feature.checkout.data.repository.OrderRepositoryImpl
import kz.ln.shop.feature.checkout.domain.repository.OrderRepository
import kz.ln.shop.feature.favorites.data.repository.FavoritesRepositoryImpl
import kz.ln.shop.feature.favorites.domain.repository.FavoritesRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindProductRepository(
        impl: ProductRepositoryImpl
    ): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(
        impl: CartRepositoryImpl
    ): CartRepository

    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(
        impl: FavoritesRepositoryImpl
    ): FavoritesRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository
}