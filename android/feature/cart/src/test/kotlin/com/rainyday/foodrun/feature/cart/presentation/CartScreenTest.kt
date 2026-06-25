package com.rainyday.foodrun.feature.cart.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.rainyday.foodrun.core.domain.model.CartItemDomain
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import com.github.takahirom.roborazzi.RoborazziRule

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class CartScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val roborazziRule = RoborazziRule(
        options = RoborazziRule.Options(
            outputDirectoryPath = "src/test/snapshots"
        )
    )

    private val sampleItems = listOf(
        CartItemDomain(
            menuItemId = "1",
            restaurantId = "r1",
            name = "Філадельфія",
            price = 245.0,
            quantity = 2
        ),
        CartItemDomain(
            menuItemId = "2",
            restaurantId = "r1",
            name = "Каліфорнія",
            price = 225.0,
            quantity = 1
        )
    )

    @Test
    fun `cart screen empty state`() {
        composeRule.setContent {
            CartScreenContent(
                uiState = CartUiState(items = emptyList()),
                onIncrement = {},
                onDecrement = {},
                onRemove = {},
                onCheckout = {}
            )
        }
        composeRule.onRoot().captureRoboImage("src/test/snapshots/cart_empty.png")
    }

    @Test
    fun `cart screen with items`() {
        composeRule.setContent {
            CartScreenContent(
                uiState = CartUiState(items = sampleItems),
                onIncrement = {},
                onDecrement = {},
                onRemove = {},
                onCheckout = {}
            )
        }
        composeRule.onRoot().captureRoboImage("src/test/snapshots/cart_with_items.png")
    }
}