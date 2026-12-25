package kz.ln.shop

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kz.ln.shop.feature.cart.presentation.CartViewModel
import kz.ln.shop.navigation.Auth
import kz.ln.shop.navigation.Catalog
import kz.ln.shop.navigation.Checkout
import kz.ln.shop.navigation.OrderSuccess
import kz.ln.shop.navigation.ProductDetails
import kz.ln.shop.navigation.ShopBottomBar
import kz.ln.shop.navigation.ShopNavHost
import kz.ln.shop.navigation.StartViewModel

@Composable
fun MainScreen() {
    val startViewModel: StartViewModel = hiltViewModel()
    val isLoggedIn by startViewModel.isLoggedIn.collectAsStateWithLifecycle()

    when (isLoggedIn) {
        null -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        false -> {
            ShopNavHost(
                navController = rememberNavController(),
                startDestination = Auth
            )
        }

        true -> {
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = backStackEntry?.destination
            val cartViewModel: CartViewModel = hiltViewModel()
            val cartState by cartViewModel.uiState.collectAsStateWithLifecycle()

            val showBottomBar = currentDestination?.hasRoute<ProductDetails>() != true &&
                    currentDestination?.hasRoute<Auth>() != true &&
                    currentDestination?.hasRoute<Checkout>() != true &&
                    currentDestination?.hasRoute<OrderSuccess>() != true

            Scaffold(
                bottomBar = {
                    if (showBottomBar) {
                        ShopBottomBar(navController, cartCount = cartState.itemCount)
                    }
                }
            ) { innerPadding ->
                ShopNavHost(
                    navController = navController,
                    startDestination = Catalog,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}