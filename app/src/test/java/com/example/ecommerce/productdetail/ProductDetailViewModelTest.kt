package com.example.ecommerce.productdetail

import androidx.lifecycle.SavedStateHandle
import com.example.ecommerce.home.FakeProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeProductRepository
    private lateinit var viewModel: ProductDetailViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeProductRepository()
        val savedStateHandle = SavedStateHandle(mapOf("productId" to 1))
        viewModel = ProductDetailViewModel(fakeRepository, savedStateHandle)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fetchProductById_updatesUiStateToSuccess() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value
        assertTrue(state is ProductDetailUiState.Success)
        val successState = state as ProductDetailUiState.Success
        assertEquals("Backpack", successState.product.title)
    }

    @Test
    fun submitInquiry_updatesInquiryStateToSuccess() = runTest {
        viewModel.submitInquiry(
            productTitle = "Backpack",
            name = "John Doe",
            email = "john@example.com",
            phone = "555-1234",
            quantity = 2
        )
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.inquiryState.value
        assertTrue(state is InquiryState.Success)
        val successState = state as InquiryState.Success
        assertEquals("John Doe", successState.customerName)
    }
}
