package kz.ln.shop.feature.checkout.presentation

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kz.ln.shop.MainDispatcherRule
import kz.ln.shop.feature.cart.domain.model.CartItem
import kz.ln.shop.feature.cart.domain.repository.CartRepository
import kz.ln.shop.feature.checkout.domain.model.DeliveryInfo
import kz.ln.shop.feature.checkout.domain.model.Order
import kz.ln.shop.feature.checkout.domain.repository.OrderRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

private class FakeOrderRepository(
    var result: Result<Long> = Result.success(42L)
) : OrderRepository {
    var placeOrderCalls = 0

    override suspend fun placeOrder(delivery: DeliveryInfo): Result<Long> {
        placeOrderCalls++
        return result
    }

    override suspend fun getOrder(id: Long): Result<Order> =
        Result.failure(NotImplementedError())

    override fun observeOrders(): Flow<List<Order>> = flowOf(emptyList())
}

class CheckoutViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val cartRepository = mockk<CartRepository>()
    private val orderRepository = FakeOrderRepository()

    private fun createViewModel(items: List<CartItem> = emptyList()): CheckoutViewModel {
        every { cartRepository.observeCart() } returns flowOf(items)
        return CheckoutViewModel(cartRepository, orderRepository)
    }

    private fun filledViewModel(): CheckoutViewModel {
        val vm = createViewModel(listOf(CartItem(1, "A", 10.0, "", 1)))
        vm.onFullNameChange("Иван Петров")
        vm.onPhoneChange("+7 701 123 45 67")
        vm.onCityChange("Алматы")
        vm.onAddressChange("ул. Абая 10")
        return vm
    }

    @Test
    fun `cart summary is calculated from items`() = runTest {
        val vm = createViewModel(
            listOf(CartItem(1, "A", 10.0, "", 2), CartItem(2, "B", 5.5, "", 1))
        )
        assertEquals(3, vm.uiState.value.itemCount)
        assertEquals(25.5, vm.uiState.value.total, 0.001)
    }

    @Test
    fun `empty form shows errors and does not place order`() = runTest {
        val vm = createViewModel()
        vm.submit()

        val state = vm.uiState.value
        assertNotNull(state.fullNameError)
        assertNotNull(state.phoneError)
        assertNotNull(state.cityError)
        assertNotNull(state.addressError)
        assertEquals(0, orderRepository.placeOrderCalls)
    }

    @Test
    fun `valid form places order and emits event`() = runTest {
        val vm = filledViewModel()

        vm.events.test {
            vm.submit()
            assertEquals(CheckoutEvent.OrderPlaced(42L), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(1, orderRepository.placeOrderCalls)
    }

    @Test
    fun `failed order shows error and stops loading`() = runTest {
        orderRepository.result = Result.failure(IllegalStateException("Корзина пуста"))
        val vm = filledViewModel()

        vm.submit()

        assertEquals("Корзина пуста", vm.uiState.value.submitError)
        assertFalse(vm.uiState.value.isSubmitting)
    }
}