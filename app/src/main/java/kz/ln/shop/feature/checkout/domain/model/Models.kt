package kz.ln.shop.feature.checkout.domain.model

enum class PaymentMethod { CARD, CASH }

data class DeliveryInfo(
    val fullName: String,
    val phone: String,
    val city: String,
    val address: String,
    val paymentMethod: PaymentMethod
)

data class Order(
    val id: Long,
    val total: Double,
    val itemCount: Int,
    val delivery: DeliveryInfo,
    val createdAt: Long
)