package com.example.ridefeedpro.ui.rider

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.ridefeedpro.R
import com.example.ridefeedpro.data.model.Ride
import com.example.ridefeedpro.data.remote.RideFirestoreSource
import com.example.ridefeedpro.ui.chat.ChatBottomSheet
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.UUID

class RiderMapActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private val source = RideFirestoreSource()
    private var activeRide: Ride? = null
    private var rideListener: ListenerRegistration? = null
    private var driverLocListener: ListenerRegistration? = null
    private val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private lateinit var statusText: TextView
    private lateinit var requestBtn: Button
    private lateinit var cancelBtn: Button
    private lateinit var chatBtn: Button
    private lateinit var backBtn: Button

    private var driverMarker: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rider_map)

        map = findViewById(R.id.map)
        statusText = findViewById(R.id.rideStatus)
        requestBtn = findViewById(R.id.requestRideBtn)
        cancelBtn = findViewById(R.id.cancelRideBtn)
        chatBtn = findViewById(R.id.chatRiderBtn)
        backBtn = findViewById(R.id.backBtn)

        map.setMultiTouchControls(true)
        map.controller.setZoom(15.0)
        map.controller.setCenter(GeoPoint(26.4499, 80.3319)) // Centered on location workspace parameters

        // BACK BUTTON - Professional clean back stack popping standard execution
        backBtn.setOnClickListener { finish() }

        requestBtn.setOnClickListener { triggerRideSearchPipeline() }
        cancelBtn.setOnClickListener { showCancellationDialog() }
        chatBtn.setOnClickListener { activeRide?.let { ChatBottomSheet(it.id).show(supportFragmentManager, "chat") } }

        syncActiveRideStream()
    }

    private fun syncActiveRideStream() {
        // Essential requirement: Background listener persists even if users press back and reopen later.
        rideListener = source.listenActiveRideForUser(myUid, false) { ride ->
            if (ride == null) {
                resetUiState()
                return@listenActiveRideForUser
            }
            activeRide = ride
            evaluateStateEngine(ride)
        }
    }

    private fun triggerRideSearchPipeline() {
        val rideId = UUID.randomUUID().toString()
        val requestedRide = Ride(
            id = rideId,
            riderId = myUid,
            pickupLat = 26.4499,
            pickupLng = 80.3319,
            dropLat = 26.4550,
            dropLng = 80.3400,
            status = "REQUESTED",
            pinCode = String.format("%04d", (1000..9999).random())
        )
        requestBtn.visibility = View.GONE
        cancelBtn.visibility = View.VISIBLE
        statusText.text = "Searching for drivers nearby like real Uber..."
        source.createRide(requestedRide) { _, _ -> }
    }

    private fun evaluateStateEngine(ride: Ride) {
        activeRide = ride
        statusText.text = "Status: ${ride.status}"

        when (ride.status) {
            "REQUESTED" -> {
                requestBtn.visibility = View.GONE
                cancelBtn.visibility = View.VISIBLE
                chatBtn.visibility = View.GONE
            }
            "ACCEPTED" -> {
                cancelBtn.visibility = View.VISIBLE
                chatBtn.visibility = View.VISIBLE
                statusText.text = "Driver Match Found! Provide validation PIN: ${ride.pinCode} on arrival."
                trackDriverLiveGps(ride.driverId)
            }
            "ARRIVED" -> {
                statusText.text = "Driver has arrived outside! Share tracking confirmation numeric safety token: ${ride.pinCode}"
            }
            "IN_PROGRESS" -> {
                cancelBtn.visibility = View.GONE // Locks down structural cancel rules mid-transit
                statusText.text = "Trip ongoing live safely. Enroute to target terminal vector points."
            }
            "COMPLETED" -> {
                showFeedbackDialog(ride.id)
                source.updateRideStatus(ride.id, "IDLE")
            }
        }
    }

    private fun trackDriverLiveGps(driverId: String) {
        driverLocListener?.remove()
        driverLocListener = source.listenDriverLocation(driverId) { loc ->
            if (loc != null) {
                val gp = GeoPoint(loc.lat, loc.lng)
                if (driverMarker == null) {
                    driverMarker = Marker(map).apply {
                        title = "Your Uber Driver"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    map.overlays.add(driverMarker)
                }
                driverMarker?.position = gp
                map.invalidate()
            }
        }
    }

    private fun showCancellationDialog() {
        val reasons = arrayOf("Long wait duration matches", "Driver demanded extra physical payments cash out rules", "Incorrect route projections", "Changed plans custom metrics")
        AlertDialog.Builder(this)
            .setTitle("Cancel Ride Booking Assignment?")
            .setItems(reasons) { _, index ->
                activeRide?.let {
                    val logs = mapOf("status" to "RIDER_CANCELLED", "cancellationReason" to reasons[index])
                    source.updateRideFields(it.id, logs) { resetUiState() }
                }
            }.show()
    }

    private fun showFeedbackDialog(rideId: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_feedback, null)
        val ratingBar = dialogView.findViewById<RatingBar>(R.id.feedbackRatingBar)
        val tagGroup = dialogView.findViewById<RadioGroup>(R.id.tagRadioGroup)

        AlertDialog.Builder(this)
            .setTitle("How was your trip experience?")
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton("Submit Performance Summary Review") { _, _ ->
                val chosenRadioId = tagGroup.checkedRadioButtonId
                val flagText = if (chosenRadioId != -1) dialogView.findViewById<RadioButton>(chosenRadioId).text.toString() else "Satisfactory Routine Route Execution"
                val scores = mapOf("riderRatingToDriver" to ratingBar.rating, "riderFeedbackTag" to flagText)
                source.updateRideFields(rideId, scores)
                Toast.makeText(this, "Feedback reported securely.", Toast.LENGTH_SHORT).show()
                resetUiState()
            }.show()
    }

    private fun resetUiState() {
        driverLocListener?.remove()
        driverMarker?.let { map.overlays.remove(it) }
        driverMarker = null
        requestBtn.visibility = View.VISIBLE
        cancelBtn.visibility = View.GONE
        chatBtn.visibility = View.GONE
        statusText.text = "Ready to request a new ride assignment workflow context map stream loop."
        map.invalidate()
    }

    override fun onDestroy() {
        super.onDestroy()
        rideListener?.remove()
        driverLocListener?.remove()
    }
}