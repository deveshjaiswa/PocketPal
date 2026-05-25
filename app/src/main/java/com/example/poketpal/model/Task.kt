package com.example.poketpal.model

data class Task(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val rewardAmount: Double = 0.0,
    val xpReward: Int = 10,
    val isCompleted: Boolean = false,
    val isApproved: Boolean = false,
    val assignedTo: String = "",
    val assignedBy: String = "",
    val dueDate: Long = 0,
    val status: String = "pending" // "pending", "completed", "approved"
)
