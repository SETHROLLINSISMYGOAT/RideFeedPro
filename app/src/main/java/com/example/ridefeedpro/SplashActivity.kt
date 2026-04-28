package com.example.ridefeedpro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.ridefeedpro.data.remote.FirebaseAuthSource
import com.example.ridefeedpro.data.repository.AuthRepository
import com.example.ridefeedpro.ui.auth.LoginActivity
import com.example.ridefeedpro.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuth.getInstance().currentUser

        if (auth != null) {
            startActivity(Intent(this, MainActivity::class.java))
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        finish()
    }
}