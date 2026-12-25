package kz.ln.shop.feature.product.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kz.ln.shop.feature.cart.domain.repository.CartRepository
import kz.ln.shop.feature.catalog.domain.repository.ProductRepository
import kz.ln.shop.navigation.ProductDetails
import javax.inject.Inject

@HiltViewModel
class ProductDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val productId = savedStateHandle.toRoute<ProductDetails>().id

    private val _uiState = MutableStateFlow<ProductDetailsUiState>(ProductDetailsUiState.Loading)
    val uiState: StateFlow<ProductDetailsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = ProductDetailsUiState.Loading
            repository.getProduct(productId).fold(
                onSuccess = { _uiState.value = ProductDetailsUiState.Success(it) },
                onFailure = {
                    _uiState.value = ProductDetailsUiState.Error(
                        it.message ?: "Неизвестная ошибка"
                    )
                }
            )
        }
    }

    fun addToCart() {
        val current = _uiState.value as? ProductDetailsUiState.Success ?: return
        viewModelScope.launch {
            cartRepository.addProduct(current.product)
        }
    }
}