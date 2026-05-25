package com.example.poketpal.model

data class Allowance(
    val id: String = "",
    val parentId: String = "",
    val childId: String = "",
    val amount: Double = 0.0,
    val frequency: String = "daily", // "daily", "weekly", "monthly"
    val nextGrantDate: Long = 0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
