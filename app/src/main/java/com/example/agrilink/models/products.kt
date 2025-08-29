package com.example.agrilink.models

data class Product(
    var productId: String? = null,
    var name: String = "",
    var description: String = "",
    var price: Double = 0.0,
    var sellerId: String? = null
)
