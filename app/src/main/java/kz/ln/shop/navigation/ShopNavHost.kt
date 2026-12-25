package kz.ln.shop.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import kz.ln.shop.feature.auth.presentation.LoginScreen
import kz.ln.shop.feature.cart.presentation.CartScreen
import kz.ln.shop.feature.catalog.presentation.CatalogScreen
import kz.ln.shop.feature.checkout.presentation.CheckoutScreen
import kz.ln.shop.feature.checkout.presentation.OrderSuccessScreen
import kz.ln.shop.feature.favorites.presentation.FavoritesScreen
import kz.ln.shop.feature.product.presentation.ProductDetailsScreen
import kz.ln.shop.feature.profile.presentation.ProfileScreen

@Composable
fun ShopNavHost(
    navController: NavHostController,
    startDestination: Any,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<Auth> {
            LoginScreen(
                onSuccess = {
                    navController.navigate(Catalog) {
                        popUpTo(Auth) { inclusive = true }
                    }
                }
            )
        }
        composable<Catalog> {
            CatalogScreen(
                onProductClick = { id -> navController.navigate(ProductDetails(id)) }
            )
        }
        composable<Favorites> {
            FavoritesScreen(
                onProductClick = { id -> navController.navigate(ProductDetails(id)) }
            )
        }
        composable<Cart> {
            CartScreen(onCheckout = { navController.navigate(Checkout) })
        }
        composable<Checkout> {
            CheckoutScreen(
                onBack = { navController.popBackStack() },
                onOrderPlaced = { orderId ->
                    navController.navigate(OrderSuccess(orderId)) {
                        popUpTo<Checkout> { inclusive = true }
                    }
                }
            )
        }
        composable<OrderSuccess> {
            OrderSuccessScreen(
                onContinue = {
                    navController.navigate(Catalog) {
                        popUpTo<Catalog>()
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<Profile> { ProfileScreen() }
        composable<ProductDetails> {
            ProductDetailsScreen(onBack = { navController.popBackStack() })
        }

    }
}

