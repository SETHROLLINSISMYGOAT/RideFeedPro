package com.example.ridefeedpro.data.remote

import com.example.ridefeedpro.data.model.ChatMessage
import com.example.ridefeedpro.data.model.DriverLocation
import com.example.ridefeedpro.data.model.Ride
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class RideFirestoreSource {

    private val db = FirebaseFirestore.getInstance()

    fun createRide(ride: Ride, cb: (Boolean, String?) -> Unit) {
        db.collection("rides").document(ride.id).set(ride)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) cb(true, null)
                else cb(false, task.exception?.message)
            }
    }

    fun updateRideStatus(rideId: String, status: String, cb: ((Boolean) -> Unit)? = null) {
        db.collection("rides").document(rideId).update("status", status)
            .addOnCompleteListener { task -> cb?.invoke(task.isSuccessful) }
    }

    fun updateRideFields(rideId: String, updates: Map<String, Any>, cb: ((Boolean) -> Unit)? = null) {
        db.collection("rides").document(rideId).update(updates)
            .addOnCompleteListener { task -> cb?.invoke(task.isSuccessful) }
    }

    fun updateDriverLocation(location: DriverLocation) {
        db.collection("drivers").document(location.uid).set(location)
    }

    fun listenDriverLocation(driverId: String, cb: (DriverLocation?) -> Unit): ListenerRegistration {
        return db.collection("drivers").document(driverId)
            .addSnapshotListener { value, _ ->
                cb(value?.toObject(DriverLocation::class.java))
            }
    }

    fun listenPendingRides(cb: (List<Ride>) -> Unit): ListenerRegistration {
        return db.collection("rides")
            .whereEqualTo("status", "REQUESTED")
            .addSnapshotListener { snapshot, _ ->
                val rides = mutableListOf<Ride>()
                snapshot?.documents?.forEach { doc ->
                    doc.toObject(Ride::class.java)?.let { rides.add(it) }
                }
                cb(rides)
            }
    }

    fun listenToActiveRide(rideId: String, cb: (Ride?, String?) -> Unit): ListenerRegistration {
        return db.collection("rides").document(rideId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    cb(null, error.message)
                    return@addSnapshotListener
                }
                cb(snapshot?.toObject(Ride::class.java), null)
            }
    }

    fun listenActiveRideForUser(userId: String, isDriver: Boolean, cb: (Ride?) -> Unit): ListenerRegistration {
        val field = if (isDriver) "driverId" else "riderId"
        return db.collection("rides")
            .whereEqualTo(field, userId)
            .whereIn("status", listOf("REQUESTED", "ACCEPTED", "ARRIVED", "IN_PROGRESS"))
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    cb(snapshot.documents.first().toObject(Ride::class.java))
                } else {
                    cb(null)
                }
            }
    }

    fun sendChatMessage(rideId: String, msg: ChatMessage) {
        db.collection("rides").document(rideId).collection("chats").document(msg.messageId).set(msg)
    }

    fun listenChatMessages(rideId: String, cb: (List<ChatMessage>) -> Unit): ListenerRegistration {
        return db.collection("rides").document(rideId).collection("chats")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                val messages = mutableListOf<ChatMessage>()
                snapshot?.documents?.forEach { doc ->
                    doc.toObject(ChatMessage::class.java)?.let { messages.add(it) }
                }
                cb(messages)
            }
    }
    fun getRideStatus(
        rideId: String,
        cb: (Ride?, String?) -> Unit
    ) {
        db.collection("rides").document(rideId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    cb(doc.toObject(Ride::class.java), null)
                } else {
                    cb(null, "Ride not found")
                }
            }
            .addOnFailureListener { e ->
                cb(null, e.message)
            }
    }
}