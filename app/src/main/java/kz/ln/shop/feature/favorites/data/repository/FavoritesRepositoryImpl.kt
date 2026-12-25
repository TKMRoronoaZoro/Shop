package kz.ln.shop.feature.favorites.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kz.ln.shop.feature.catalog.domain.model.Product
import kz.ln.shop.feature.favorites.data.local.FavoriteDao
import kz.ln.shop.feature.favorites.data.mapper.toFavoriteEntity
import kz.ln.shop.feature.favorites.data.mapper.toProduct
import kz.ln.shop.feature.favorites.domain.repository.FavoritesRepository
import javax.inject.Inject

class FavoritesRepositoryImpl @Inject constructor(
    private val dao: FavoriteDao
) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<Product>> =
        dao.observeAll().map { list -> list.map { it.toProduct() } }

    override fun observeFavoriteIds(): Flow<Set<Int>> =
        dao.observeIds().map { it.toSet() }

    override suspend fun toggle(product: Product) {
        dao.toggle(product.toFavoriteEntity())
    }
}