package kz.ln.shop.feature.checkout.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kz.ln.shop.feature.checkout.domain.model.Order
import kz.ln.shop.feature.checkout.domain.repository.OrderRepository
import kz.ln.shop.navigation.OrderSuccess
import javax.inject.Inject

sealed interface OrderSuccessUiState {
    data object Loading : OrderSuccessUiState
    data class Success(val order: Order) : OrderSuccessUiState
    data class Error(val message: String) : OrderSuccessUiState
}

@HiltViewModel
class OrderSuccessViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: OrderRepository
) : ViewModel() {

    private val orderId = savedStateHandle.toRoute<OrderSuccess>().orderId

    val uiState: StateFlow<OrderSuccessUiState> = flow {
        emit(
            repository.getOrder(orderId).fold(
                onSuccess = { OrderSuccessUiState.Success(it) },
                onFailure = { OrderSuccessUiState.Error(it.message ?: "Ошибка") }
            )
        )
    }.stateIn(viewModelScope, SharingStarted.Lazily, OrderSuccessUiState.Loading)
}