package com.example.ridefeedpro.data.repository

import com.example.ridefeedpro.data.model.DriverLocation
import com.example.ridefeedpro.data.model.Ride
import com.example.ridefeedpro.data.remote.RideFirestoreSource

class RideRepository(
    private val source: RideFirestoreSource
) {
    fun createRide(ride: Ride, cb: (Boolean, String?) -> Unit) {
        source.createRide(ride, cb)
    }

    fun updateRideStatus(rideId: String, status: String) {
        source.updateRideStatus(rideId, status)
    }

    fun updateDriverLocation(location: DriverLocation) {
        source.updateDriverLocation(location)
    }

    fun listenDriverLocation(driverId: String, cb: (DriverLocation?) -> Unit) {
        source.listenDriverLocation(driverId, cb)
    }

    fun listenPendingRides(cb: (List<Ride>) -> Unit) {
        source.listenPendingRides(cb)
    }

    fun getRideStatus(rideId: String, cb: (Ride?, String?) -> Unit) {
        source.getRideStatus(rideId, cb)
    }
}