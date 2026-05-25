package com.example.ridefeedpro.ui.auth
import android.R.id.message
import android.content.ContentValues.TAG
import android.content.Intent
import android.util.Log
import com.google.android.gms.common.api.ApiException
import android.widget.EditText
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.Credential
import androidx.credentials.CustomCredential
import com.example.ridefeedpro.MainActivity
import com.example.ridefeedpro.R
import com.example.ridefeedpro.data.remote.FirebaseAuthSource
import com.example.ridefeedpro.data.remote.FirestoreSource
import com.example.ridefeedpro.data.repository.AuthRepository
import com.example.ridefeedpro.data.repository.UserRepository
import com.example.ridefeedpro.viewmodel.AuthViewModel
import com.example.ridefeedpro.viewmodel.UserViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class LoginActivity : AppCompatActivity() {
    private lateinit var authViewModel: AuthViewModel
    private lateinit var googleClient: GoogleSignInClient
    private lateinit var auth : FirebaseAuth
    val userViewModel = UserViewModel(
        UserRepository(FirestoreSource())
    )

    private val RC_SIGN_IN = 100
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        auth = FirebaseAuth.getInstance()

        // Sign out any existing sessions to prevent auto-login
        FirebaseAuth.getInstance().signOut()

        authViewModel = AuthViewModel(AuthRepository(FirebaseAuthSource()))
        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.password)
        val googleBtn = findViewById<Button>(R.id.googleBtn)
        val login = findViewById<Button>(R.id.loginBtn)
        val singup= findViewById<TextView>(R.id.goSignup)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("824148466297-ss1233s5rhnbo4lpjltsk5510a4olme8.apps.googleusercontent.com")
            .requestEmail()
            .build()

        googleClient = GoogleSignIn.getClient(this, gso)
        // Sign out to clear cached account
        googleClient.signOut()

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
                       Toast.makeText(this, "Login failed: $error", Toast.LENGTH_SHORT).show()
                   }

               }
           }
        }
        googleBtn.setOnClickListener {
            startActivityForResult(googleClient.signInIntent, RC_SIGN_IN)
        }
        singup.setOnClickListener {
            startActivity(android.content.Intent(this, SignupActivity::class.java))
        }




    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        Log.d("GOOGLE_DEBUG", "onActivityResult called")

        if (requestCode == RC_SIGN_IN) {

            val task = GoogleSignIn.getSignedInAccountFromIntent(data)

            try {
                val account = task.getResult(ApiException::class.java)

                firebaseAuthWithGoogle(account.idToken!!)

            } catch (e: Exception) {
                Toast.makeText(this, "Google Sign-In failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun firebaseAuthWithGoogle(idToken: String) {
        Log.d("GOOGLE_DEBUG", "Firebase auth start")
        val credential = GoogleAuthProvider.getCredential(idToken, null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Sign in success, update UI with the signed-in user's information
                    Log.d(TAG, "signInWithCredential:success")
                    Toast.makeText(this, "Google Login successful", Toast.LENGTH_SHORT).show()

                    val firebaseUser = FirebaseAuth.getInstance().currentUser

                    if (firebaseUser != null) {

                        val uid = firebaseUser.uid


                        userViewModel.getUser(uid) { existingUser, error ->

                            if (existingUser == null) {

                                // CREATE NEW USER
                                val user = com.example.ridefeedpro.data.model.User(
                                    uid = firebaseUser.uid,
                                    email = firebaseUser.email ?: "",
                                    name = firebaseUser.displayName ?: "",
                                    image = firebaseUser.photoUrl?.toString() ?: "",
                                    userType = "rider",
                                    createdAt = System.currentTimeMillis()
                                )

                                userViewModel.createUser(user) { success, error ->
                                    if (success) {
                                        Log.d("FIRESTORE", "User created")
                                    } else {
                                        Log.d("FIRESTORE", error ?: "Error")
                                    }

                                    startActivity(Intent(this, MainActivity::class.java))
                                    finish()
                                }

                            } else {
                                // USER ALREADY EXISTS
                                Log.d("FIRESTORE", "User already exists")

                                startActivity(Intent(this, MainActivity::class.java))
                                finish()
                            }
                        }
                    }
                }
            }

    }


}
