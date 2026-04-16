package com.example.ridefeedpro.ui.auth
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.ridefeedpro.R
import com.example.ridefeedpro.data.remote.FirebaseAuthSource
import com.example.ridefeedpro.data.repository.AuthRepository
import com.example.ridefeedpro.viewmodel.AuthViewModel

class SignupActivity : AppCompatActivity() {

    private val viewModel = AuthViewModel(AuthRepository(FirebaseAuthSource()))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.password)
        val signupBtn = findViewById<Button>(R.id.signupBtn)

        signupBtn.setOnClickListener {

            val em = email.text.toString()
            val pw = password.text.toString()

            viewModel.signup(em, pw) { success, error ->

                if (success) {
                    Toast.makeText(this, "Signup success", Toast.LENGTH_SHORT).show()
                    val intent = android.content.Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, error ?: "Error", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}