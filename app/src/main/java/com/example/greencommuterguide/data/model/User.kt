package com.example.greencommuterguide.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImage: String = "",
    val totalDistance: Double = 0.0,
    val totalCO2: Double = 0.0
)
