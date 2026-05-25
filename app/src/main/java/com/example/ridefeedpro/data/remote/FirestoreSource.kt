package com.example.ridefeedpro.data.remote

import com.example.ridefeedpro.data.model.User
import com.google.firebase.firestore.FirebaseFirestore

class FirestoreSource {
    private val db = FirebaseFirestore.getInstance()

    fun createUser(user: User, cb: (Boolean, String?) -> Unit) {
        db.collection("users").document(user.uid).set(user)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) cb(true, null)
                else cb(false, task.exception?.message)
            }
    }

    fun getUser(uid: String, cb: (User?, String?) -> Unit) {
        db.collection("users").document(uid).get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.toObject(User::class.java)
                    cb(user, null)
                } else {
                    cb(null, task.exception?.message)
                }
            }
    }
}