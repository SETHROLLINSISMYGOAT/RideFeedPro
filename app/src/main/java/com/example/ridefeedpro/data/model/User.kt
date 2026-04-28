package com.example.ridefeedpro.data.model

class User(
    val uid: String = "",
    val email: String = "",

    val name: String = "",
    val image:String = "",
    val createdAt: Long = System.currentTimeMillis()


)