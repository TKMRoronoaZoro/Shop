package kz.ln.shop.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.ln.shop.feature.auth.domain.model.User
import kz.ln.shop.feature.auth.domain.repository.AuthRepository
import kz.ln.shop.feature.checkout.domain.model.Order
import kz.ln.shop.feature.checkout.domain.repository.OrderRepository
import javax.inject.Inject

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Success(val user: User) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: AuthRepository,
    orderRepository: OrderRepository
) : ViewModel() {

    val orders: StateFlow<List<Order>> = orderRepository.observeOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            repository.getCurrentUser().fold(
                onSuccess = { _uiState.value = ProfileUiState.Success(it) },
                onFailure = {
                    _uiState.value = ProfileUiState.Error(
                        it.message ?: "Неизвестная ошибка"
                    )
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

}