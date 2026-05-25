package com.example.ridefeedpro.data.model

data class Post(
    val id: String = "",
    val userId: String = "",
    val imageUrl: String = "",
    val caption: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {

    constructor() : this("", "", "", "", System.currentTimeMillis())
}