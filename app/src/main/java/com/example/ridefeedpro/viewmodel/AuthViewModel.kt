package com.example.ridefeedpro.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ridefeedpro.data.repository.AuthRepository

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {
    fun login(email: String, pass: String, cb: (Boolean, String?) -> Unit) {
        repo.login(email, pass, cb)
    }

    fun signup(email: String, pass: String, cb: (Boolean, String?) -> Unit) {
        repo.signup(email, pass, cb)
    }

    fun checkSession(): Boolean {
        return repo.isLoggedIn()
    }
}
