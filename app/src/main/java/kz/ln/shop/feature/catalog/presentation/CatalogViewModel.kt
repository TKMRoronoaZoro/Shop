package kz.ln.shop.feature.catalog.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.ln.shop.feature.catalog.domain.model.Category
import kz.ln.shop.feature.catalog.domain.model.Product
import kz.ln.shop.feature.catalog.domain.repository.ProductRepository
import kz.ln.shop.feature.favorites.domain.repository.FavoritesRepository
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val repository: ProductRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    val products: Flow<PagingData<Product>> = combine(
        _searchQuery
            .map { it.trim() }
            .debounce { query -> if (query.isEmpty()) 0L else 400L }
            .distinctUntilChanged(),
        _selectedCategory
    ) { query, category ->
        query to category
    }.flatMapLatest { (query, category) ->
        repository.getProductsPaged(query, category)
    }.cachedIn(viewModelScope)

    val favoriteIds: StateFlow<Set<Int>> = favoritesRepository.observeFavoriteIds()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet()
        )

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories().onSuccess { _categories.value = it }
        }
    }

    fun reloadCategories() {
        if (_categories.value.isEmpty()) loadCategories()
    }

    fun onQueryChange(value: String) {
        _searchQuery.value = value
    }

    fun onCategorySelected(slug: String?) {
        _selectedCategory.value = slug
    }

    fun toggleFavorite(product: Product) {
        viewModelScope.launch { favoritesRepository.toggle(product) }
    }
}