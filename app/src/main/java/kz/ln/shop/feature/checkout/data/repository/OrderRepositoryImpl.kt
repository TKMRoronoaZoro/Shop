package kz.ln.shop.feature.checkout.data.repository

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kz.ln.shop.core.database.ShopDatabase
import kz.ln.shop.feature.cart.data.local.CartDao
import kz.ln.shop.feature.checkout.data.local.OrderDao
import kz.ln.shop.feature.checkout.data.local.OrderEntity
import kz.ln.shop.feature.checkout.data.mapper.toDomain
import kz.ln.shop.feature.checkout.data.mapper.toOrderItem
import kz.ln.shop.feature.checkout.domain.model.DeliveryInfo
import kz.ln.shop.feature.checkout.domain.model.Order
import kz.ln.shop.feature.checkout.domain.repository.OrderRepository
import javax.inject.Inject

class OrderRepositoryImpl @Inject constructor(
    private val database: ShopDatabase,
    private val orderDao: OrderDao,
    private val cartDao: CartDao
) : OrderRepository {

    override suspend fun placeOrder(delivery: DeliveryInfo): Result<Long> = runCatching {
        database.withTransaction {
            val cartItems = cartDao.getAll()
            check(cartItems.isNotEmpty()) { "Корзина пуста" }

            val total = Math.round(cartItems.sumOf { it.unitPrice * it.quantity } * 100) / 100.0
            val orderId = orderDao.insertOrder(
                OrderEntity(
                    fullName = delivery.fullName,
                    phone = delivery.phone,
                    city = delivery.city,
                    address = delivery.address,
                    paymentMethod = delivery.paymentMethod.name,
                    total = total,
                    createdAt = System.currentTimeMillis()
                )
            )
            orderDao.insertItems(cartItems.map { it.toOrderItem(orderId) })
            cartDao.clear()
            orderId
        }
    }

    override suspend fun getOrder(id: Long): Result<Order> = runCatching {
        orderDao.getOrder(id)?.toDomain() ?: error("Заказ не найден")
    }

    override fun observeOrders(): Flow<List<Order>> =
        orderDao.observeOrders().map { list -> list.map { it.toDomain() } }
}