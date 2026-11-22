package com.example.ecommerce.data

import com.google.gson.annotations.SerializedName

data class Rating(
    @SerializedName(value = "rate", alternate = ["score"])
    val rate: Double,
    val count: Int
)

data class Product(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    @SerializedName(value = "image", alternate = ["imageUrl"])
    val image: String?,
    val rating: Rating?
)
