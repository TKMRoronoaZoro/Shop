package kz.ln.shop.feature.checkout.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.ln.shop.feature.cart.domain.repository.CartRepository
import kz.ln.shop.feature.checkout.domain.model.DeliveryInfo
import kz.ln.shop.feature.checkout.domain.model.PaymentMethod
import kz.ln.shop.feature.checkout.domain.repository.OrderRepository
import kz.ln.shop.feature.checkout.domain.validation.CheckoutValidation
import javax.inject.Inject

data class CheckoutUiState(
    val fullName: String = "",
    val phone: String = "",
    val city: String = "",
    val address: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CARD,
    val fullNameError: String? = null,
    val phoneError: String? = null,
    val cityError: String? = null,
    val addressError: String? = null,
    val itemCount: Int = 0,
    val total: Double = 0.0,
    val isSubmitting: Boolean = false,
    val submitError: String? = null
)

sealed interface CheckoutEvent {
    data class OrderPlaced(val orderId: Long) : CheckoutEvent
}

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    private val _events = Channel<CheckoutEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            cartRepository.observeCart().collect { items ->
                _uiState.update { state ->
                    state.copy(
                        itemCount = items.sumOf { item -> item.quantity },
                        total = Math.round(items.sumOf { item -> item.total } * 100) / 100.0
                    )
                }
            }
        }
    }

    fun onFullNameChange(v: String) = _uiState.update { it.copy(fullName = v, fullNameError = null) }
    fun onPhoneChange(v: String) = _uiState.update { it.copy(phone = v, phoneError = null) }
    fun onCityChange(v: String) = _uiState.update { it.copy(city = v, cityError = null) }
    fun onAddressChange(v: String) = _uiState.update { it.copy(address = v, addressError = null) }
    fun onPaymentChange(v: PaymentMethod) = _uiState.update { it.copy(paymentMethod = v) }

    fun submit() {
        val s = _uiState.value
        if (s.isSubmitting) return

        val nameError = CheckoutValidation.validateName(s.fullName)
        val phoneError = CheckoutValidation.validatePhone(s.phone)
        val cityError = CheckoutValidation.validateCity(s.city)
        val addressError = CheckoutValidation.validateAddress(s.address)

        if (listOf(nameError, phoneError, cityError, addressError).any { it != null }) {
            _uiState.update {
                it.copy(
                    fullNameError = nameError,
                    phoneError = phoneError,
                    cityError = cityError,
                    addressError = addressError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            val delivery = DeliveryInfo(
                fullName = s.fullName.trim(),
                phone = s.phone.trim(),
                city = s.city.trim(),
                address = s.address.trim(),
                paymentMethod = s.paymentMethod
            )
            orderRepository.placeOrder(delivery).fold(
                onSuccess = { orderId ->
                    _uiState.update { it.copy(isSubmitting = false) }
                    _events.send(CheckoutEvent.OrderPlaced(orderId))
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = error.message ?: "Не удалось оформить заказ"
                        )
                    }
                }
            )
        }
    }
}