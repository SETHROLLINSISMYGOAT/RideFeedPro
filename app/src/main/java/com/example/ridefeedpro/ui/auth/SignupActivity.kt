package com.example.ridefeedpro.ui.auth
import android.content.Intent
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.ridefeedpro.MainActivity
import com.example.ridefeedpro.R
import com.example.ridefeedpro.data.model.User
import com.example.ridefeedpro.data.remote.FirebaseAuthSource
import com.example.ridefeedpro.data.remote.FirestoreSource
import com.example.ridefeedpro.data.repository.AuthRepository
import com.example.ridefeedpro.data.repository.UserRepository
import com.example.ridefeedpro.viewmodel.AuthViewModel
import com.example.ridefeedpro.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class SignupActivity : AppCompatActivity() {

    private val viewModel = AuthViewModel(AuthRepository(FirebaseAuthSource()))

    private val  userViewModel = UserViewModel(UserRepository(FirestoreSource()))

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.password)
        val signupBtn = findViewById<Button>(R.id.signupBtn)
        val userTypeGroup = findViewById<RadioGroup>(R.id.userTypeGroup)






        signupBtn.setOnClickListener {

            val em = email.text.toString().trim()
            val pw = password.text.toString().trim()
            val userType = if (userTypeGroup.checkedRadioButtonId == R.id.driverRadio) "driver" else "rider"

            if (em.isEmpty() || pw.isEmpty()) {
                Toast.makeText(this, "Enter all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.signup(em, pw) { success, error ->

                if (success) {

                    val firebaseUser = FirebaseAuth.getInstance().currentUser

                    if (firebaseUser == null) {
                        Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
                        return@signup
                    }

                    val user = User(
                        uid = firebaseUser.uid,
                        email = firebaseUser.email ?: em,
                        name = "User",
                        image = "",
                        userType = userType,
                        createdAt = System.currentTimeMillis()
                    )

                    userViewModel.createUser(user) { success, error ->

                        if (success) {
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(this, error ?: "Error creating user", Toast.LENGTH_SHORT).show()
                        }
                    }

                } else {
                    Toast.makeText(this, error ?: "Signup failed", Toast.LENGTH_SHORT).show()
                }
            }
        }



    }
}