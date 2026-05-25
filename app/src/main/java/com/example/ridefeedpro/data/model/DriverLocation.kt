package com.example.ridefeedpro.data.model

data class DriverLocation(
    val uid: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0
) {
    constructor() : this("", 0.0, 0.0)
}