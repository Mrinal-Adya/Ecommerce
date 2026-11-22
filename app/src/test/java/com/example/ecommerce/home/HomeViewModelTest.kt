package com.example.ecommerce.home

import com.example.ecommerce.data.InquiryRequest
import com.example.ecommerce.data.InquiryResponse
import com.example.ecommerce.data.Product
import com.example.ecommerce.data.Rating
import com.example.ecommerce.repository.ProductRepository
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
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeProductRepository
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeProductRepository()
        viewModel = HomeViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fetchProducts_updatesUiStateToSuccess() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Success)
        val successState = state as HomeUiState.Success
        assertEquals(2, successState.products.size)
    }
}

class FakeProductRepository : ProductRepository {

    private val sampleProducts = listOf(
        Product(
            id = 1,
            title = "Backpack",
            price = 50.0,
            description = "Durable backpack",
            category = "bags",
            image = "https://example.com/1.png",
            rating = Rating(rate = 4.5, count = 100)
        ),
        Product(
            id = 2,
            title = "T-Shirt",
            price = 20.0,
            description = "Cotton t-shirt",
            category = "men's clothing",
            image = "https://example.com/2.png",
            rating = Rating(rate = 4.0, count = 50)
        )
    )

    override suspend fun getProducts(): Result<List<Product>> {
        return Result.success(sampleProducts)
    }

    override suspend fun searchProducts(query: String): Result<List<Product>> {
        return Result.success(sampleProducts.filter { it.title.contains(query, ignoreCase = true) })
    }

    override suspend fun getProductById(id: Int): Result<Product> {
        val product = sampleProducts.find { it.id == id }
        return if (product != null) Result.success(product) else Result.failure(Exception("Not found"))
    }

    override suspend fun sendInquiry(request: InquiryRequest): Result<InquiryResponse> {
        return Result.success(InquiryResponse(message = "Inquiry sent", success = true))
    }
}
