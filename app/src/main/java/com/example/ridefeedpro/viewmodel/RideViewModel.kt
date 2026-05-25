package com.example.ridefeedpro.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ridefeedpro.data.model.DriverLocation
import com.example.ridefeedpro.data.model.Ride
import com.example.ridefeedpro.data.repository.RideRepository

class RideViewModel(private val repo: RideRepository) : ViewModel() {

    fun createRide(ride: Ride, cb: (Boolean, String?) -> Unit) {
        repo.createRide(ride, cb)
    }

    fun updateRideStatus(rideId: String, status: String) {
        repo.updateRideStatus(rideId, status)
    }

    fun updateDriverLocation(location: DriverLocation) {
        repo.updateDriverLocation(location)
    }

    fun listenDriverLocation(driverId: String, cb: (DriverLocation?) -> Unit) {
        repo.listenDriverLocation(driverId, cb)
    }

    fun listenPendingRides(cb: (List<Ride>) -> Unit) {
        repo.listenPendingRides(cb)
    }

    fun getRideStatus(rideId: String, cb: (Ride?, String?) -> Unit) {
        repo.getRideStatus(rideId, cb)
    }
}