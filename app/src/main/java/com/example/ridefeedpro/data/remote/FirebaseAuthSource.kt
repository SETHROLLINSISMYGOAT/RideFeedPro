package com.example.ridefeedpro.data.remote

import com.google.firebase.auth.FirebaseAuth

class FirebaseAuthSource {

    private val auth = FirebaseAuth.getInstance()

    fun login(email: String, pass: String, cb: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) cb(true, null)
                else cb(false, task.exception?.message)
            }
    }

    fun signup(email: String, pass: String, cb: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) cb(true, null)
                else cb(false, task.exception?.message)
            }
    }

    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    fun logout() = auth.signOut()
}
