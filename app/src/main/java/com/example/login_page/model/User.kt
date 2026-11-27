package com.example.login_page.model

import java.io.Serializable

data class User(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val image: String = "",
    val mobile: Long = 0L,
    val gender: String = "",
    val profileCompleted: Boolean = false
) : Serializable
