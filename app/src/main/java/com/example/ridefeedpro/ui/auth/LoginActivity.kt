package com.example.ridefeedpro.ui.auth
import android.R.id.message
import android.widget.EditText
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ridefeedpro.R
import com.example.ridefeedpro.data.remote.FirebaseAuthSource
import com.example.ridefeedpro.data.repository.AuthRepository
import com.example.ridefeedpro.viewmodel.AuthViewModel

class LoginActivity : AppCompatActivity() {
    private lateinit var authViewModel: AuthViewModel
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        authViewModel = AuthViewModel(AuthRepository(FirebaseAuthSource()))
        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.password)
        val login = findViewById<Button>(R.id.loginBtn)
        val singup= findViewById<TextView>(R.id.goSignup)
        login.setOnClickListener {
            val emailText = email.text.toString()
            val passwordText = password.text.toString()
           if(emailText.isEmpty() || passwordText.isEmpty()){
               Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
               return@setOnClickListener
           } else {
               authViewModel.login(emailText, passwordText) { success, error ->

                   if (success) {

                       Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show()

                           // Navigate to MainActivity
                       startActivity(android.content.Intent(this, com.example.ridefeedpro.MainActivity::class.java))
                       finish()
                   }
                   else {
                       Toast.makeText(this, "Login failed: $message", Toast.LENGTH_SHORT).show()
                   }

               }
           }
        }
        singup.setOnClickListener {
            startActivity(android.content.Intent(this, SignupActivity::class.java))
        }
    }
}