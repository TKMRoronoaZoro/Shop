package kz.ln.shop.feature.cart.presentation

import android.view.View
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.ln.shop.feature.cart.domain.model.CartItem
import kz.ln.shop.feature.cart.domain.repository.CartRepository
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val repository: CartRepository
) : ViewModel() {

    val uiState: StateFlow<CartUiState> = repository.observeCart()
        .map{items ->
            CartUiState(
                items = items,
                total = Math.round(items.sumOf{it.total} * 100)/100.0,
                itemCount = items.sumOf{it.quantity}
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CartUiState()

        )

    fun increase(productId: Int){
        viewModelScope.launch{repository.increase(productId)}
    }

    fun decrease(productId: Int) {
        viewModelScope.launch { repository.decrease(productId) }
    }

    fun remove(productId: Int) {
        viewModelScope.launch { repository.remove(productId) }
    }
}