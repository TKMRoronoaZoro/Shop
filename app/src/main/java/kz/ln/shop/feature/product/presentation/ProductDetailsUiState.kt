package kz.ln.shop.feature.product.presentation

import kz.ln.shop.feature.catalog.domain.model.Product

sealed interface ProductDetailsUiState {
    data object Loading : ProductDetailsUiState
    data class Success(val product: Product) : ProductDetailsUiState
    data class Error(val message: String) : ProductDetailsUiState
}