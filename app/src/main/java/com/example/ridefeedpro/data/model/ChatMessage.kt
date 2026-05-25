package com.example.ridefeedpro.data.model

data class ChatMessage(
    val messageId: String = "",
    val senderId: String = "",
    val messageText: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", System.currentTimeMillis())
}