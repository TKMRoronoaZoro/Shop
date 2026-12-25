package kz.ln.shop.feature.checkout.domain.repository

import kotlinx.coroutines.flow.Flow
import kz.ln.shop.feature.checkout.domain.model.DeliveryInfo
import kz.ln.shop.feature.checkout.domain.model.Order

interface OrderRepository {
    suspend fun placeOrder(delivery: DeliveryInfo): Result<Long>
    suspend fun getOrder(id: Long): Result<Order>
    fun observeOrders(): Flow<List<Order>>
}