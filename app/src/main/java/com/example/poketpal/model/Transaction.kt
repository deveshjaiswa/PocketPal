package com.example.poketpal.model

data class Transaction(
    val id: String = "",
    val amount: Double = 0.0,
    val title: String = "",
    val description: String = "",
    val category: String = "Others", 
    val type: String = "others", // "allowance", "reward", "send", "request"
    val isDebit: Boolean = true,
    val senderId: String = "",
    val receiverId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = "",
    val status: String = "completed"
)
