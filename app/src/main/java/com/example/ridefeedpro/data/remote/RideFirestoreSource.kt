package com.example.ridefeedpro.data.remote



import com.example.ridefeedpro.data.model.DriverLocation
import com.example.ridefeedpro.data.model.Ride
import com.google.firebase.firestore.FirebaseFirestore

class RideFirestoreSource {

    private val db = FirebaseFirestore.getInstance()

    fun createRide(
        ride: Ride,
        cb: (Boolean, String?) -> Unit
    ) {

        db.collection("rides")
            .document(ride.id)
            .set(ride)
            .addOnCompleteListener {

                if (it.isSuccessful) {
                    cb(true, null)
                } else {
                    cb(false, it.exception?.message)
                }
            }
    }

    fun updateRideStatus(
        rideId: String,
        status: String
    ) {

        db.collection("rides")
            .document(rideId)
            .update("status", status)
    }

    fun updateDriverLocation(
        location: DriverLocation
    ) {

        db.collection("drivers")
            .document(location.uid)
            .set(location)
    }

    fun listenDriverLocation(
        driverId: String,
        cb: (DriverLocation?) -> Unit
    ) {

        db.collection("drivers")
            .document(driverId)
            .addSnapshotListener { value, _ ->

                val driver =
                    value?.toObject(DriverLocation::class.java)

                cb(driver)
            }
    }
}