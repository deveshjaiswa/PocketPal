package com.example.poketpal.model

data class Wallet(
    val userId: String = "",
    val balance: Double = 0.0,
    val dailyAllowance: Double = 0.0,
    val allowanceFrequency: String = "none", // "daily", "weekly", "monthly", "none"
    val lastAllowanceDate: Long = 0,
    val isFrozen: Boolean = false
)
