package kz.ln.shop.feature.catalog.domain.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kz.ln.shop.feature.catalog.domain.model.Category
import kz.ln.shop.feature.catalog.domain.model.Product

interface ProductRepository {

    fun getProductsPaged(
        query: String = "",
        categorySlug: String? = null
    ): Flow<PagingData<Product>>

    suspend fun getProduct(id: Int): Result<Product>

    suspend fun getCategories(): Result<List<Category>>

    suspend fun refreshCatalog(): Result<Unit>
}