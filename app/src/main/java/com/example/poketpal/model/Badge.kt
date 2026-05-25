package com.example.poketpal.model

data class Badge(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val iconEmoji: String = "🏅",
    val requiredXp: Int = 0
)
