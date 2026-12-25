package kz.ln.shop.feature.cart.domain.repository

import kotlinx.coroutines.flow.Flow
import kz.ln.shop.feature.cart.domain.model.CartItem
import kz.ln.shop.feature.catalog.domain.model.Product

interface  CartRepository{
    fun observeCart(): Flow<List<CartItem>>
    suspend fun addProduct(product: Product)
    suspend fun increase(productId: Int)
    suspend fun decrease(productId: Int)
    suspend fun remove(productId: Int)
}