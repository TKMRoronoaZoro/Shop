package kz.ln.shop.feature.checkout.data.mapper

import kz.ln.shop.feature.cart.data.local.CartItemEntity
import kz.ln.shop.feature.checkout.data.local.OrderItemEntity
import kz.ln.shop.feature.checkout.data.local.OrderWithItems
import kz.ln.shop.feature.checkout.domain.model.DeliveryInfo
import kz.ln.shop.feature.checkout.domain.model.Order
import kz.ln.shop.feature.checkout.domain.model.PaymentMethod

fun CartItemEntity.toOrderItem(orderId: Long): OrderItemEntity = OrderItemEntity(
    orderId = orderId,
    productId = productId,
    title = title,
    unitPrice = unitPrice,
    thumbnailUrl = thumbnailUrl,
    quantity = quantity
)

fun OrderWithItems.toDomain(): Order = Order(
    id = order.id,
    total = order.total,
    itemCount = items.sumOf { it.quantity },
    delivery = DeliveryInfo(
        fullName = order.fullName,
        phone = order.phone,
        city = order.city,
        address = order.address,
        paymentMethod = PaymentMethod.valueOf(order.paymentMethod)
    ),
    createdAt = order.createdAt
)