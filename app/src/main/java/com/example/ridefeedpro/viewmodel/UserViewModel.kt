package com.example.ridefeedpro.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ridefeedpro.data.model.User
import com.example.ridefeedpro.data.repository.UserRepository

class UserViewModel(private val repo : UserRepository) : ViewModel() {
    fun createUser(user : User, cb: (Boolean, String?) -> Unit) {
        repo.createUser(user , cb)
    }
    fun getUser(uid: String, cb: (User?, String?) -> Unit) {
        repo.getUser(uid, cb)
    }

}