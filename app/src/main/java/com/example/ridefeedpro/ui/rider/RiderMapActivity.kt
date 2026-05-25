package com.example.ridefeedpro.ui.rider

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ridefeedpro.R
import com.example.ridefeedpro.data.model.Ride
import com.example.ridefeedpro.data.remote.RideFirestoreSource
import com.example.ridefeedpro.data.repository.RideRepository
import com.example.ridefeedpro.viewmodel.RideViewModel
import com.google.firebase.auth.FirebaseAuth
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.util.*

class RiderMapActivity : AppCompatActivity() {

    private lateinit var map: MapView

    private val viewModel = RideViewModel(
        RideRepository(
            RideFirestoreSource()
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osm", MODE_PRIVATE)
        )

        setContentView(R.layout.activity_rider_map)

        map = findViewById(R.id.map)

        val requestRideBtn =
            findViewById<Button>(R.id.requestRideBtn)

        requestRideBtn.setOnClickListener {

            val user =
                FirebaseAuth.getInstance().currentUser
                    ?: return@setOnClickListener

            val ride = Ride(
                id = UUID.randomUUID().toString(),
                riderId = user.uid,

                pickupLat = 28.6139,
                pickupLng = 77.2090,

                dropLat = 28.7041,
                dropLng = 77.1025
            )

            viewModel.createRide(ride) { success, error ->

                if (success) {

                    Toast.makeText(
                        this,
                        "Ride Requested",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        error,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}