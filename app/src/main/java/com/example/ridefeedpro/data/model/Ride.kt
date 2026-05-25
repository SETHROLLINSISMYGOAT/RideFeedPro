package com.example.ridefeedpro.data.model

data class Ride(
    val id: String = "",
    val riderId: String = "",
    val driverId: String = "",
    val pickupLat: Double = 0.0,
    val pickupLng: Double = 0.0,
    val dropLat: Double = 0.0,
    val dropLng: Double = 0.0,
    val status: String = "IDLE", // IDLE, REQUESTED, ACCEPTED, ARRIVED, IN_PROGRESS, COMPLETED, RIDER_CANCELLED, DRIVER_CANCELLED
    val pinCode: String = "",
    val cancellationReason: String = "",
    val riderRatingToDriver: Float = 0.0f,
    val riderFeedbackTag: String = "", // e.g., "Demanding Extra Cash", "Rash Driving"
    val driverRatingToRider: Float = 0.0f,
    val timestamp: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", 0.0, 0.0, 0.0, 0.0, "IDLE", "", "", 0.0f, "", 0.0f, System.currentTimeMillis())
}