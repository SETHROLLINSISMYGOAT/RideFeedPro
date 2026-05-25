package com.example.ridefeedpro.data.model

data class User(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val image: String = "",
    val userType: String = "rider",
    val createdAt: Long = System.currentTimeMillis()
) {

    constructor() : this("", "", "", "", "rider", System.currentTimeMillis())
}