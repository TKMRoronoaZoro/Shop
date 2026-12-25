package kz.ln.shop.feature.catalog.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kz.ln.shop.core.database.ShopDatabase
import kz.ln.shop.feature.catalog.data.mapper.toDomain
import kz.ln.shop.feature.catalog.data.mapper.toEntity
import kz.ln.shop.feature.catalog.data.paging.ProductsPagingSource
import kz.ln.shop.feature.catalog.data.paging.ProductsRemoteMediator
import kz.ln.shop.feature.catalog.data.remote.ProductApi
import kz.ln.shop.feature.catalog.domain.model.Category
import kz.ln.shop.feature.catalog.domain.model.Product
import kz.ln.shop.feature.catalog.domain.repository.ProductRepository
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApi,
    private val database: ShopDatabase
) : ProductRepository {

    private val pagingConfig = PagingConfig(
        pageSize = PAGE_SIZE,
        initialLoadSize = PAGE_SIZE,
        enablePlaceholders = false
    )

    @OptIn(ExperimentalPagingApi::class)
    override fun getProductsPaged(
        query: String,
        categorySlug: String?
    ): Flow<PagingData<Product>> {
        val isFiltered = query.isNotBlank() || categorySlug != null

        return if (isFiltered) {
            Pager(
                config = pagingConfig,
                pagingSourceFactory = { ProductsPagingSource(api, query, categorySlug) }
            ).flow
        } else {
            Pager(
                config = pagingConfig,
                remoteMediator = ProductsRemoteMediator(api, database),
                pagingSourceFactory = { database.productDao().pagingSource() }
            ).flow.map { pagingData -> pagingData.map { it.toDomain() } }
        }
    }

    override suspend fun getProduct(id: Int): Result<Product> =
        runCatching { api.getProduct(id).toDomain() }
            .recoverCatching { error ->
                database.productDao().getById(id)?.toDomain() ?: throw error
            }

    override suspend fun getCategories(): Result<List<Category>> = runCatching {
        api.getCategories().map { it.toDomain() }
    }

    private companion object {
        const val PAGE_SIZE = 20
    }

    override suspend fun refreshCatalog(): Result<Unit> = runCatching {
        val response = api.getProducts(limit = PAGE_SIZE, skip = 0)
        val now = System.currentTimeMillis()
        val items = response.products.mapIndexed { index, dto ->
            dto.toEntity(orderIndex = index, cachedAt = now)
        }
        database.withTransaction {
            database.productDao().clearAll()
            database.productDao().insertAll(items)
        }
    }
}