package kz.ln.shop.feature.favorites.domain.repository

import kotlinx.coroutines.flow.Flow
import kz.ln.shop.feature.catalog.domain.model.Product

interface FavoritesRepository {
    fun observeFavorites(): Flow<List<Product>>
    fun observeFavoriteIds(): Flow<Set<Int>>
    suspend fun toggle(product: Product)
}