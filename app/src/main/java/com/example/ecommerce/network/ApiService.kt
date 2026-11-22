package com.example.ecommerce.network

import com.example.ecommerce.data.InquiryRequest
import com.example.ecommerce.data.InquiryResponse
import com.example.ecommerce.data.Product
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("products")
    suspend fun getProducts(): Response<List<Product>>

    @GET("products")
    suspend fun searchProducts(@Query("q") query: String): Response<List<Product>>

    @GET("products/{id}")
    suspend fun getProductById(@Path("id") id: Int): Response<Product>

    @POST("enquiries")
    suspend fun sendInquiry(@Body request: InquiryRequest): Response<InquiryResponse>
}
