package com.example.ecommerce.data

import com.google.gson.annotations.SerializedName

data class InquiryRequest(
    @SerializedName(value = "customerName", alternate = ["name"])
    val name: String,

    @SerializedName(value = "customerEmail", alternate = ["email"])
    val email: String,

    @SerializedName(value = "customerPhone", alternate = ["phone"])
    val phone: String,

    val productId: Int? = null,
    val productTitle: String? = null,
    val quantity: Int = 1
)

data class InquiryResponse(
    val message: String? = null,
    val success: Boolean = true
)
