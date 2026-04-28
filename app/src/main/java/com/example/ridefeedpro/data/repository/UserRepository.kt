package com.example.ridefeedpro.data.repository

import com.example.ridefeedpro.data.model.User
import com.example.ridefeedpro.data.remote.FirestoreSource

class UserRepository(private val firestore : FirestoreSource) {
    fun createUser(user: User, cb: (Boolean, String?) -> Unit) {
        firestore.createUser(user, cb)
    }
    fun getUser(uid: String, cb: (User?, String?) -> Unit) {
        firestore.getUser(uid, cb)
    }
}