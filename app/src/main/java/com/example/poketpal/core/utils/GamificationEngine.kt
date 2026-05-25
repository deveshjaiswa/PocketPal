package com.example.poketpal.core.utils

import com.example.poketpal.model.Badge
import com.example.poketpal.model.User
import kotlin.math.floor
import kotlin.math.sqrt

object GamificationEngine {
    
    /**
     * Calculate level based on XP. 
     * Formula: Level = floor(sqrt(XP / 100)) + 1
     */
    fun calculateLevel(xp: Int): Int {
        if (xp <= 0) return 1
        return floor(sqrt(xp.toDouble() / 100)).toInt() + 1
    }

    /**
     * Calculate XP needed for next level.
     */
    fun xpForNextLevel(currentLevel: Int): Int {
        return (currentLevel * currentLevel) * 100
    }

    /**
     * Check if user earned new badges.
     */
    fun checkNewBadges(user: User, allBadges: List<Badge>): List<Badge> {
        val earnedBadgeIds = user.badges.toSet()
        return allBadges.filter { badge ->
            !earnedBadgeIds.contains(badge.id) && user.xp >= badge.requiredXp
        }
    }

    /**
     * Predefined badges for the app.
     */
    val availableBadges = listOf(
        Badge("1", "First Saver", "Saved your first ₹100", "💰", 100),
        Badge("2", "Task Master", "Completed 5 tasks", "🏆", 500),
        Badge("3", "Consistent King", "Maintained a 7-day streak", "🔥", 1000),
        Badge("4", "Goal Getter", "Reached your first savings goal", "🎯", 2000),
        Badge("5", "Fortune 500", "Reached level 10", "✨", 5000)
    )
}
