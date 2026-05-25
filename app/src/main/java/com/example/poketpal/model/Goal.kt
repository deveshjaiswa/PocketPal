package com.example.poketpal.model

data class Goal(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val targetAmount: Double = 0.0,
    val currentAmount: Double = 0.0,
    val imageUrl: String = "",
    val category: String = "other",
    val deadline: Long = 0,
    val autoSaveAmount: Double = 0.0,
    val isCompleted: Boolean = false
)
