package kz.ln.shop.feature.cart.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kz.ln.shop.feature.cart.data.local.CartDao
import kz.ln.shop.feature.cart.data.mapper.toCartEntity
import kz.ln.shop.feature.cart.data.mapper.toDomain
import kz.ln.shop.feature.cart.domain.model.CartItem
import kz.ln.shop.feature.cart.domain.repository.CartRepository
import kz.ln.shop.feature.catalog.domain.model.Product
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val dao: CartDao
) : CartRepository {

    override fun observeCart(): Flow<List<CartItem>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addProduct(product: Product) {
        dao.addOrIncrement(product.toCartEntity())
    }

    override suspend fun increase(productId: Int) {
        dao.incrementQuantity(productId)
    }

    override suspend fun decrease(productId: Int) {
        dao.decrementQuantity(productId)
    }

    override suspend fun remove(productId: Int){
        dao.delete(productId)
    }
}