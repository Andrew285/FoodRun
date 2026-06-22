package com.rainyday.foodrun.feature.cart.presentation

import app.cash.turbine.test
import com.rainyday.foodrun.core.domain.model.CartItemDomain
import com.rainyday.foodrun.core.domain.repository.CartRepository
import com.rainyday.foodrun.feature.cart.domain.usecases.AddToCartUseCase
import com.rainyday.foodrun.feature.cart.domain.usecases.ClearCartUseCase
import com.rainyday.foodrun.feature.cart.domain.usecases.GetCartItemsUseCase
import com.rainyday.foodrun.feature.cart.domain.usecases.RemoveFromCartUseCase
import com.rainyday.foodrun.feature.cart.domain.usecases.UpdateQuantityUseCase
import io.mockk.*
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CartViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    private lateinit var cartRepository: CartRepository
    private lateinit var cartViewModel: CartViewModel

    private val testItem = CartItemDomain(
        menuItemId = "item-1",
        restaurantId = "restaurant-1",
        name = "Філадельфія",
        price = 245.0,
        quantity = 1
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        cartRepository = mockk(relaxed = true)

        every { cartRepository.getCartItems() } returns flowOf(emptyList())
        every { cartRepository.getCartItemCount() } returns flowOf(0)

        cartViewModel = CartViewModel(
            getCartItems = GetCartItemsUseCase(cartRepository),
            addToCart = AddToCartUseCase(cartRepository),
            removeFromCart = RemoveFromCartUseCase(cartRepository),
            updateQuantity = UpdateQuantityUseCase(cartRepository),
            clearCart = ClearCartUseCase(cartRepository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is empty`() = runTest {
        cartViewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isEmpty)
            assertEquals(0, state.totalItems)
            assertEquals(0.0, state.totalPrice)
        }
    }

    @Test
    fun `addItem calls repository addItem when item is new`() = runTest {
        cartViewModel.addItem(testItem)
        advanceUntilIdle()

        coVerify { cartRepository.addItem(testItem) }
    }

    @Test
    fun `addItem calls updateQuantity when item already exists`() = runTest(testDispatcher) {
        every { cartRepository.getCartItems() } returns flowOf(listOf(testItem))

        cartViewModel = CartViewModel(
            getCartItems = GetCartItemsUseCase(cartRepository),
            addToCart = AddToCartUseCase(cartRepository),
            removeFromCart = RemoveFromCartUseCase(cartRepository),
            updateQuantity = UpdateQuantityUseCase(cartRepository),
            clearCart = ClearCartUseCase(cartRepository)
        )
        val job = launch { cartViewModel.uiState.collect {} }
        advanceUntilIdle()

        cartViewModel.addItem(testItem)
        advanceUntilIdle()

        coVerify { cartRepository.updateQuantity("item-1", 2) }
        coVerify(exactly = 0) { cartRepository.addItem(any()) }
        job.cancel()
    }

    @Test
    fun `removeItem calls repository removeItem`() = runTest {
        cartViewModel.removeItem("item-1")
        advanceUntilIdle()

        coVerify { cartRepository.removeItem("item-1") }
    }

    @Test
    fun `incrementQuantity increases quantity by 1`() = runTest(testDispatcher) {
        every { cartRepository.getCartItems() } returns flowOf(listOf(testItem))

        cartViewModel = CartViewModel(
            getCartItems = GetCartItemsUseCase(cartRepository),
            addToCart = AddToCartUseCase(cartRepository),
            removeFromCart = RemoveFromCartUseCase(cartRepository),
            updateQuantity = UpdateQuantityUseCase(cartRepository),
            clearCart = ClearCartUseCase(cartRepository)
        )
        val job = launch { cartViewModel.uiState.collect {} }
        advanceUntilIdle()

        cartViewModel.incrementQuantity("item-1")
        advanceUntilIdle()

        coVerify { cartRepository.updateQuantity("item-1", 2) }
        job.cancel()
    }

    @Test
    fun `decrementQuantity removes item when quantity is 1`() = runTest(testDispatcher) {
        every { cartRepository.getCartItems() } returns flowOf(listOf(testItem))

        cartViewModel = CartViewModel(
            getCartItems = GetCartItemsUseCase(cartRepository),
            addToCart = AddToCartUseCase(cartRepository),
            removeFromCart = RemoveFromCartUseCase(cartRepository),
            updateQuantity = UpdateQuantityUseCase(cartRepository),
            clearCart = ClearCartUseCase(cartRepository)
        )
        val job = launch { cartViewModel.uiState.collect {} }
        advanceUntilIdle()

        cartViewModel.decrementQuantity("item-1")
        advanceUntilIdle()

        // UpdateQuantityUseCase calls removeItem when quantity <= 0
        coVerify { cartRepository.removeItem("item-1") }
        job.cancel()
    }
}