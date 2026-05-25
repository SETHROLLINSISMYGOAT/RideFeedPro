package com.example.ridefeedpro.data.model

data class Ride(
    val id: String = "",
    val riderId: String = "",
    val driverId: String = "",

    val pickupLat: Double = 0.0,
    val pickupLng: Double = 0.0,

    val dropLat: Double = 0.0,
    val dropLng: Double = 0.0,

    val status: String = "REQUESTED",

    val timestamp: Long = System.currentTimeMillis()
)