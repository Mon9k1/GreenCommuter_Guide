package com.example.greencommuterguide.data.model

import com.google.firebase.Timestamp

data class DangerReport(
    val id: String = "",
    val reporterUid: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val description: String = "",
    val timestamp: Timestamp = Timestamp.now()
)
