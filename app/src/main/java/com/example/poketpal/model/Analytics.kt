package com.example.poketpal.model

data class Analytics(
    val totalSaved: Double = 0.0,
    val totalSpent: Double = 0.0,
    val categoryBreakdown: Map<String, Double> = emptyMap()
)
