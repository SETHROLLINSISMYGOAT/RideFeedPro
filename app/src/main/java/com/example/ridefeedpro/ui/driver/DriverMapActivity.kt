package com.example.ridefeedpro.ui.driver

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.ridefeedpro.R
import com.example.ridefeedpro.data.model.DriverLocation
import com.example.ridefeedpro.data.remote.RideFirestoreSource
import com.example.ridefeedpro.data.repository.RideRepository
import com.example.ridefeedpro.viewmodel.RideViewModel
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth

class DriverMapActivity : AppCompatActivity() {

    private val viewModel = RideViewModel(
        RideRepository(
            RideFirestoreSource()
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_driver_map)

        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            1
        )

        val fused =
            LocationServices.getFusedLocationProviderClient(this)

        if (
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        fused.lastLocation.addOnSuccessListener { location: Location? ->

            if (location != null) {

                val user =
                    FirebaseAuth.getInstance().currentUser
                        ?: return@addOnSuccessListener

                val driverLocation = DriverLocation(
                    uid = user.uid,
                    lat = location.latitude,
                    lng = location.longitude
                )

                viewModel.updateDriverLocation(driverLocation)
            }
        }
    }
}