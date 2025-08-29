package com.example.agrilink.models

data class Order(
    var orderId: String? = null,
    var itemName: String? = null,
    var quantity: Int? = null,
    var status: String? = "Pending"
)
