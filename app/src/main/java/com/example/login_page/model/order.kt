package com.example.login_page.model

import com.google.firebase.Timestamp

data class Order(
    val orderId: String = "",
    val userId: String = "",
    val products: List<OrderItem> = emptyList(),

    // CART = Shopping cart
    // PENDING = Order placed
    // CONFIRMED = Accepted by shop
    // READY = Ready for collection
    // COMPLETED = Order completed
    val status: String = "CART",

    // Time when the customer places the order
    val placedAt: Timestamp? = null
)

data class OrderItem(
    val productId: String = "",
    val qty: Int = 0
)