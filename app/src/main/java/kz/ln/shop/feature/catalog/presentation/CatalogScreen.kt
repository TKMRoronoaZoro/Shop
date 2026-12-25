package kz.ln.shop.feature.catalog.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import kotlinx.coroutines.launch
import kz.ln.shop.feature.catalog.presentation.components.CategoryChips
import kz.ln.shop.feature.catalog.presentation.components.OfflineBanner
import kz.ln.shop.feature.catalog.presentation.components.ProductCard
import kz.ln.shop.feature.catalog.presentation.components.SearchField

@Composable
fun CatalogScreen(
    onProductClick: (Int) -> Unit,
    viewModel: CatalogViewModel = hiltViewModel()
) {
    val products = viewModel.products.collectAsLazyPagingItems()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        SearchField(
            query = query,
            onQueryChange = {
                viewModel.onQueryChange(it)
                scope.launch { gridState.scrollToItem(0) }
            }
        )

        if (categories.isNotEmpty()) {
            CategoryChips(
                categories = categories,
                selectedSlug = selectedCategory,
                onSelect = {
                    viewModel.onCategorySelected(it)
                    scope.launch { gridState.scrollToItem(0) }
                },
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Box(Modifier.weight(1f)) {
            val refreshState = products.loadState.refresh

            when {
                refreshState is LoadState.Loading && products.itemCount == 0 -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                refreshState is LoadState.Error && products.itemCount == 0 -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(refreshState.error.message ?: "Неизвестная ошибка")
                        Button(
                            onClick = {
                                viewModel.reloadCategories()
                                products.retry()
                            }
                        ) {
                            Text("Повторить")
                        }
                    }
                }

                refreshState is LoadState.NotLoading && products.itemCount == 0 -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Ничего не найдено",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    Column(Modifier.fillMaxSize()) {
                        if (products.loadState.mediator?.refresh is LoadState.Error) {
                            OfflineBanner(onRetry = { products.refresh() })
                        }

                        LazyVerticalGrid(
                            state = gridState,
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                count = products.itemCount,
                                key = products.itemKey { it.id }
                            ) { index ->
                                val product = products[index]
                                if (product != null) {
                                    ProductCard(
                                        product = product,
                                        isFavorite = product.id in favoriteIds,
                                        onClick = { onProductClick(product.id) },
                                        onFavoriteClick = { viewModel.toggleFavorite(product) }
                                    )
                                }
                            }

                            when (products.loadState.append) {
                                is LoadState.Loading -> {
                                    item(span = { GridItemSpan(maxLineSpan) }) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator()
                                        }
                                    }
                                }

                                is LoadState.Error -> {
                                    item(span = { GridItemSpan(maxLineSpan) }) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("Не удалось загрузить ещё")
                                            Button(onClick = { products.retry() }) {
                                                Text("Повторить")
                                            }
                                        }
                                    }
                                }

                                else -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}



