package com.example.ecommerce.repository

import com.example.ecommerce.data.InquiryRequest
import com.example.ecommerce.data.InquiryResponse
import com.example.ecommerce.data.Product
import com.example.ecommerce.data.Rating
import com.example.ecommerce.network.ApiService
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class ProductRepositoryTest {

    private lateinit var fakeApiService: FakeApiService
    private lateinit var repository: ProductRepositoryImpl

    @Before
    fun setUp() {
        fakeApiService = FakeApiService()
        repository = ProductRepositoryImpl(fakeApiService)
    }

    @Test
    fun getProducts_returnsSuccessList() = runTest {
        val result = repository.getProducts()
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
    }

    @Test
    fun getProductById_returnsMatchingProduct() = runTest {
        val result = repository.getProductById(1)
        assertTrue(result.isSuccess)
        assertEquals("Backpack", result.getOrNull()?.title)
    }

    @Test
    fun searchProducts_returnsFilteredResults() = runTest {
        val result = repository.searchProducts("Shirt")
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.size)
        assertEquals("T-Shirt", result.getOrNull()?.first()?.title)
    }

    @Test
    fun sendInquiry_returnsSuccessfulResponse() = runTest {
        val request = InquiryRequest(
            name = "Jane Doe",
            email = "jane@example.com",
            phone = "1234567890",
            productId = 1,
            productTitle = "Backpack",
            quantity = 1
        )
        val result = repository.sendInquiry(request)
        assertTrue(result.isSuccess)
        assertEquals("Inquiry received", result.getOrNull()?.message)
    }
}

class FakeApiService : ApiService {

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

    override suspend fun getProducts(): Response<List<Product>> {
        return Response.success(sampleProducts)
    }

    override suspend fun searchProducts(query: String): Response<List<Product>> {
        val filtered = sampleProducts.filter { it.title.contains(query, ignoreCase = true) }
        return Response.success(filtered)
    }

    override suspend fun getProductById(id: Int): Response<Product> {
        val product = sampleProducts.find { it.id == id }
        return if (product != null) {
            Response.success(product)
        } else {
            Response.error(404, "Not found".toResponseBody(null))
        }
    }

    override suspend fun sendInquiry(request: InquiryRequest): Response<InquiryResponse> {
        return Response.success(InquiryResponse(message = "Inquiry received", success = true))
    }
}
