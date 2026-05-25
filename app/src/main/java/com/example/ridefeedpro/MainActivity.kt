package com.example.ridefeedpro

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.ridefeedpro.data.remote.FirestoreSource
import com.example.ridefeedpro.data.repository.UserRepository
import com.example.ridefeedpro.ui.auth.LoginActivity
import com.example.ridefeedpro.ui.driver.DriverMapActivity
import com.example.ridefeedpro.ui.rider.RiderMapActivity
import com.example.ridefeedpro.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private val userViewModel = UserViewModel(UserRepository(FirestoreSource()))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val riderBtn = findViewById<Button>(R.id.riderBtn)
        val driverBtn = findViewById<Button>(R.id.driverBtn)
        val logoutBtn = findViewById<Button>(R.id.logoutBtn)

        logoutBtn.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        riderBtn.setOnClickListener {
            startActivity(Intent(this, RiderMapActivity::class.java))
        }

        driverBtn.setOnClickListener {
            startActivity(Intent(this, DriverMapActivity::class.java))
        }

        val firebaseUser = FirebaseAuth.getInstance().currentUser
        if (firebaseUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        userViewModel.getUser(firebaseUser.uid) { user, _ ->
            if (user != null) {
                // Display real user profile status at top header bar configuration


                if (user.userType == "rider") {
                    // CRITICAL: Strictly clear out visibility paths into professional driver dashboards if logged in as a rider
                    driverBtn.visibility = View.GONE
                } else if (user.userType == "driver") {
                    riderBtn.visibility = View.VISIBLE
                    driverBtn.visibility = View.VISIBLE
                }
            }
        }
    }
}