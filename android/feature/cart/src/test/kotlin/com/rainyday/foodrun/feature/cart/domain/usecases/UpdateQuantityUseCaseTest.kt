package com.rainyday.foodrun.feature.cart.domain.usecases

import com.rainyday.foodrun.core.domain.repository.CartRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class UpdateQuantityUseCaseTest {

    private lateinit var repository: CartRepository
    private lateinit var useCase: UpdateQuantityUseCase

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        useCase = UpdateQuantityUseCase(repository)
    }

    @Test
    fun `calls updateQuantity when quantity is positive`() = runTest {
        useCase("item-1", 3)
        coVerify { repository.updateQuantity("item-1", 3) }
        coVerify(exactly = 0) { repository.removeItem(any()) }
    }

    @Test
    fun `calls removeItem when quantity is zero`() = runTest {
        useCase("item-1", 0)
        coVerify { repository.removeItem("item-1") }
        coVerify(exactly = 0) { repository.updateQuantity(any(), any()) }
    }

    @Test
    fun `calls removeItem when quantity is negative`() = runTest {
        useCase("item-1", -1)
        coVerify { repository.removeItem("item-1") }
        coVerify(exactly = 0) { repository.updateQuantity(any(), any()) }
    }
}