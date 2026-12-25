package kz.ln.shop.feature.catalog.presentation

import android.os.Message
import kz.ln.shop.feature.catalog.domain.model.Product

sealed interface CatalogUiState {
    data object Loading : CatalogUiState
    data class Success(
        val products: List<Product>,
        val favoriteIds: Set<Int> = emptySet()
    ) : CatalogUiState
    data class Error(val message: String) : CatalogUiState
}