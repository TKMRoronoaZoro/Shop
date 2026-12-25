package kz.ln.shop.feature.cart.presentation.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import kz.ln.shop.feature.cart.domain.model.CartItem
import kz.ln.shop.ui.theme.ShopTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CartItemRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val item = CartItem(
        productId = 1,
        title = "Red Lipstick",
        unitPrice = 10.0,
        thumbnailUrl = "",
        quantity = 1
    )

    @Test
    fun showsTitleAndQuantity() {
        composeRule.setContent {
            ShopTheme {
                CartItemRow(item = item, onIncrease = {}, onDecrease = {}, onRemove = {})
            }
        }

        composeRule.onNodeWithText("Red Lipstick").assertIsDisplayed()
        composeRule.onNodeWithText("1").assertIsDisplayed()
    }

    @Test
    fun plusButtonCallsOnIncrease() {
        var increased = false
        composeRule.setContent {
            ShopTheme {
                CartItemRow(
                    item = item,
                    onIncrease = { increased = true },
                    onDecrease = {},
                    onRemove = {}
                )
            }
        }

        composeRule.onNodeWithText("+").performClick()

        assertTrue(increased)
    }

    @Test
    fun minusIsDisabledWhenQuantityIsOne() {
        composeRule.setContent {
            ShopTheme {
                CartItemRow(item = item, onIncrease = {}, onDecrease = {}, onRemove = {})
            }
        }

        composeRule.onNodeWithText("−").assertIsNotEnabled()
    }

    @Test
    fun minusCallsOnDecreaseWhenQuantityAboveOne() {
        var decreased = false
        composeRule.setContent {
            ShopTheme {
                CartItemRow(
                    item = item.copy(quantity = 2),
                    onIncrease = {},
                    onDecrease = { decreased = true },
                    onRemove = {}
                )
            }
        }

        composeRule.onNodeWithText("−").performClick()

        assertTrue(decreased)
    }

    @Test
    fun deleteButtonCallsOnRemove() {
        var removed = false
        composeRule.setContent {
            ShopTheme {
                CartItemRow(
                    item = item,
                    onIncrease = {},
                    onDecrease = {},
                    onRemove = { removed = true }
                )
            }
        }

        composeRule.onNodeWithContentDescription("Удалить").performClick()

        assertTrue(removed)
    }
}