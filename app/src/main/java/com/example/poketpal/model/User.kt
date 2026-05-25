package com.example.poketpal.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "", // "parent" or "child"
    val parentUid: String? = null,
    val xp: Int = 0,
    val level: Int = 1,
    val coins: Int = 0,
    val badges: List<String> = emptyList(),
    val spendingLimit: Double = 0.0,
    val avatarUrl: String = "",
    val streak: Int = 0,
    val lastLoginDate: Long = 0
)
