package com.example.ridefeedpro.data.repository

import com.example.ridefeedpro.data.remote.FirebaseAuthSource

class AuthRepository(private val source: FirebaseAuthSource) {
    fun login(email: String, pass: String, cb: (Boolean, String?) -> Unit) {
        source.login(email, pass, cb)
    }
    fun signup(email: String, pass: String, cb: (Boolean, String?) -> Unit) {
        source.signup(email, pass, cb)
    }
    fun isLoggedIn() = source.isLoggedIn()
    fun logout() = source.logout()
}