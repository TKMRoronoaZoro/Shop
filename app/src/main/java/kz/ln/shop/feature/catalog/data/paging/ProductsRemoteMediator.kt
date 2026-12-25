package kz.ln.shop.feature.catalog.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.paging.RemoteMediator.InitializeAction
import androidx.paging.RemoteMediator.MediatorResult
import androidx.room.withTransaction
import kotlinx.coroutines.CancellationException
import kz.ln.shop.core.database.ShopDatabase
import kz.ln.shop.feature.catalog.data.local.ProductEntity
import kz.ln.shop.feature.catalog.data.mapper.toEntity
import kz.ln.shop.feature.catalog.data.remote.ProductApi

@OptIn(ExperimentalPagingApi::class)
class ProductsRemoteMediator(
    private val api: ProductApi,
    private val database: ShopDatabase
) : RemoteMediator<Int, ProductEntity>() {

    private val dao = database.productDao()

    override suspend fun initialize(): InitializeAction {
        val oldest = dao.oldestCachedAt()
        val isFresh = oldest != null &&
                System.currentTimeMillis() - oldest < CACHE_TTL_MS

        return if (isFresh) {
            InitializeAction.SKIP_INITIAL_REFRESH
        } else {
            InitializeAction.LAUNCH_INITIAL_REFRESH
        }
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ProductEntity>
    ): MediatorResult {
        val skip = when (loadType) {
            LoadType.REFRESH -> 0
            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> dao.count()
        }

        return try {
            val response = api.getProducts(
                limit = state.config.pageSize,
                skip = skip
            )
            val now = System.currentTimeMillis()
            val items = response.products.mapIndexed { index, dto ->
                dto.toEntity(orderIndex = skip + index, cachedAt = now)
            }

            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    dao.clearAll()
                }
                dao.insertAll(items)
            }

            val endReached = response.products.isEmpty() ||
                    skip + response.products.size >= response.total

            MediatorResult.Success(endOfPaginationReached = endReached)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            MediatorResult.Error(e)
        }
    }

    private companion object {
        const val CACHE_TTL_MS = 60 * 60 * 1000L
    }
}