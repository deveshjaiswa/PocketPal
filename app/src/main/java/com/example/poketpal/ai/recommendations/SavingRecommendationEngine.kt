package com.example.poketpal.ai.recommendations

import com.example.poketpal.model.Goal
import com.example.poketpal.model.Wallet

object SavingRecommendationEngine {
    fun generateTips(wallet: Wallet, insights: List<SpendingInsight>, goals: List<Goal>): List<String> {
        val tips = mutableListOf<String>()

        // 1. Goal-based tips
        goals.filter { !it.isCompleted }.forEach { goal ->
            val remaining = goal.targetAmount - goal.currentAmount
            if (remaining > 0) {
                val dailySave = remaining / 30 // 30 day target
                tips.add("Save ₹${dailySave.toInt()} every day to get your '${goal.title}' in just a month! 🎯")
            }
        }

        // 2. Spending-based tips
        insights.find { it.category == "Games" || it.category == "Snacks" }?.let { insight ->
            if (insight.percentage > 0.2f) {
                tips.add("If you spend 10% less on ${insight.category}, you could reach your goals much faster! 💡")
            }
        }

        // 3. Balance-based tips
        if (wallet.balance > 1000) {
            tips.add("Great balance! Why not put ₹200 into your savings goal today? 💰")
        }

        return if (tips.isEmpty()) listOf("Keep track of every rupee to become a master saver! 🚀") else tips
    }
}
