package com.example.ridefeedpro.ui.driver

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.ridefeedpro.R
import com.example.ridefeedpro.data.model.DriverLocation
import com.example.ridefeedpro.data.model.Ride
import com.example.ridefeedpro.data.remote.RideFirestoreSource
import com.example.ridefeedpro.ui.chat.ChatBottomSheet
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration

class DriverMapActivity : AppCompatActivity() {

    private val source = RideFirestoreSource()
    private val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private var activeRide: Ride? = null

    private var pendingRidesListener: ListenerRegistration? = null
    private var activeRideListener: ListenerRegistration? = null

    private lateinit var statusText: TextView
    private lateinit var acceptBtn: Button
    private lateinit var rejectBtn: Button
    private lateinit var updateLocationBtn: Button
    private lateinit var completeRideBtn: Button
    private lateinit var cancelBtn: Button
    private lateinit var chatBtn: Button
    private lateinit var backBtn: Button

    private var mockLat = 26.4480
    private var mockLng = 80.3300

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_driver_map)

        statusText = findViewById(R.id.rideStatusText)
        acceptBtn = findViewById(R.id.acceptRideBtn)
        rejectBtn = findViewById(R.id.rejectRideBtn)
        updateLocationBtn = findViewById(R.id.updateLocationBtn)
        completeRideBtn = findViewById(R.id.completeRideBtn) ?: Button(this) // Fallback protection mechanisms
        cancelBtn = findViewById(R.id.cancelRideDriverBtn)
        chatBtn = findViewById(R.id.chatDriverBtn)
        backBtn = findViewById(R.id.backBtn)

        backBtn.setOnClickListener { finish() }

        updateLocationBtn.setOnClickListener { simulateLocationCoordinatesPingMovement() }
        cancelBtn.setOnClickListener { triggerDriverCancellationPipeline() }
        chatBtn.setOnClickListener { activeRide?.let { ChatBottomSheet(it.id).show(supportFragmentManager, "chat") } }

        beginIncomingRideRequestsScannerPipeline()
        syncActiveRideStatusChannel()
    }

    private fun beginIncomingRideRequestsScannerPipeline() {
        pendingRidesListener = source.listenPendingRides { list ->
            if (list.isNotEmpty() && activeRide == null) {
                val targetRide = list.first()
                statusText.text = "Incoming Ride Offer Detected! Matching vector targets from point map locations."
                acceptBtn.isEnabled = true
                acceptBtn.visibility = View.VISIBLE
                rejectBtn.visibility = View.VISIBLE

                acceptBtn.setOnClickListener {
                    val parameters = mapOf("status" to "ACCEPTED", "driverId" to myUid)
                    source.updateRideFields(targetRide.id, parameters) { success ->
                        if (success) {
                            acceptBtn.visibility = View.GONE
                            rejectBtn.visibility = View.GONE
                            cancelBtn.visibility = View.VISIBLE
                            chatBtn.visibility = View.VISIBLE
                        }
                    }
                }

                rejectBtn.setOnClickListener {
                    acceptBtn.visibility = View.GONE
                    rejectBtn.visibility = View.GONE
                    statusText.text = "Scanning matching databases for structural ride targets..."
                }
            }
        }
    }

    private fun syncActiveRideStatusChannel() {
        activeRideListener = source.listenActiveRideForUser(myUid, true) { ride ->
            if (ride == null) {
                resetDriverDashboardContext()
                return@listenActiveRideForUser
            }
            activeRide = ride
            processRideStateMatrix(ride)
        }
    }

    private fun processRideStateMatrix(ride: Ride) {
        statusText.text = "Active Booking Code State Context: ${ride.status}"
        when (ride.status) {
            "ACCEPTED" -> {
                completeRideBtn.visibility = View.VISIBLE
                completeRideBtn.text = "Confirm Arrived Outside Point Location"
                completeRideBtn.setOnClickListener {
                    source.updateRideStatus(ride.id, "ARRIVED")
                }
            }
            "ARRIVED" -> {
                completeRideBtn.text = "Verify Trip Secure Numeric Validation Safety OTP"
                completeRideBtn.setOnClickListener { promptSecurePinHandshakeSheet(ride) }
            }
            "IN_PROGRESS" -> {
                cancelBtn.visibility = View.GONE
                completeRideBtn.text = "End Route Trip Complete Metrics Standard"
                completeRideBtn.setOnClickListener {
                    source.updateRideStatus(ride.id, "COMPLETED") {
                        Toast.makeText(this, "Real-time stats aggregated metrics database pipelines verified structural updates complete.", Toast.LENGTH_LONG).show()
                        resetDriverDashboardContext()
                    }
                }
            }
        }
    }

    private fun promptSecurePinHandshakeSheet(ride: Ride) {
        val inputField = EditText(this).apply { hint = "Ex: 1234" }
        AlertDialog.Builder(this)
            .setTitle("Enter Verification PIN to Board Rider")
            .setMessage("Ask client traveler for the visual safety checking token key digit metrics displayed on terminal devices:")
            .setView(inputField)
            .setPositiveButton("Verify Identity Safety Code") { _, _ ->
                val cleanTokenString = inputField.text.toString().trim()
                if (cleanTokenString == ride.pinCode) {
                    source.updateRideStatus(ride.id, "IN_PROGRESS")
                } else {
                    Toast.makeText(this, "Security Authentication Code Key Failed Validation Metrics Rule Checks!", Toast.LENGTH_LONG).show()
                }
            }.show()
    }

    private fun simulateLocationCoordinatesPingMovement() {
        mockLat += 0.0012
        mockLng += 0.0009
        source.updateDriverLocation(DriverLocation(myUid, mockLat, mockLng))
        Toast.makeText(this, "Live GPS Position Coordinates Synchronized Successfully.", Toast.LENGTH_SHORT).show()
    }

    private fun triggerDriverCancellationPipeline() {
        AlertDialog.Builder(this)
            .setTitle("Abort Booking Confirmation Operations Tasks?")
            .setMessage("This metric will impact professional internal quality performance indicators flags directly parameters workflow logs.")
            .setPositiveButton("Confirm Immediate Dropout Action Drops") { _, _ ->
                activeRide?.let {
                    source.updateRideStatus(it.id, "DRIVER_CANCELLED") { resetDriverDashboardContext() }
                }
            }.setNegativeButton("Dismiss Context Safely", null).show()
    }

    private fun resetDriverDashboardContext() {
        activeRide = null
        cancelBtn.visibility = View.GONE
        chatBtn.visibility = View.GONE
        completeRideBtn.visibility = View.GONE
        acceptBtn.visibility = View.GONE
        rejectBtn.visibility = View.GONE
        statusText.text = "Searching system nodes protocols for incoming dispatch travel bookings requests..."
    }

    override fun onDestroy() {
        super.onDestroy()
        pendingRidesListener?.remove()
        activeRideListener?.remove()
    }
}