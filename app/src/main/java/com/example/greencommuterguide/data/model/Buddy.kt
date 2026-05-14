package com.example.greencommuterguide.data.model

data class Buddy(
    val id: String = "",
    val name: String = "",
    val distance: String = "",
    val status: String = "Online",
    val profileImage: String = "" // URL or identifier
)
