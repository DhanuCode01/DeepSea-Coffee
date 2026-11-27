
package com.example.login_page.model

data class Product(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val category: String = "Coffee",
    val rating: Double = 0.0,
    val stockQuantity: Int = 0,
    val isActive: Boolean = true
)
