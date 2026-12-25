package kz.ln.shop.feature.catalog.data.paging


import android.graphics.pdf.LoadParams
import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.CancellationException
import kz.ln.shop.feature.catalog.data.mapper.toDomain
import kz.ln.shop.feature.catalog.data.remote.ProductApi
import kz.ln.shop.feature.catalog.domain.model.Product

class ProductsPagingSource(
    private val api: ProductApi,
    private val query: String,
    private val categorySlug: String?
) : PagingSource<Int, Product>() {

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val skip = params.key ?: 0

        return try {
            val searching = query.isNotBlank()
            val combined = searching && categorySlug != null

            val response = when {
                combined -> api.searchProducts(query, limit = 0, skip = 0)
                searching -> api.searchProducts(query, params.loadSize, skip)
                categorySlug != null -> api.getProductsByCategory(categorySlug, params.loadSize, skip)
                else -> api.getProducts(params.loadSize, skip)
            }

            var products = response.products.toDomain()
            if (combined) {
                products = products.filter { it.category == categorySlug }
            }

            val nextSkip = skip + response.products.size
            val hasMore = !combined && nextSkip < response.total

            LoadResult.Page(
                data = products,
                prevKey = null,
                nextKey = if (hasMore) nextSkip else null
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}