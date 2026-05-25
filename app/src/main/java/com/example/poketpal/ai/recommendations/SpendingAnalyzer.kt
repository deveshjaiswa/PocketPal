package com.example.poketpal.ai.recommendations

import com.example.poketpal.model.Transaction
import java.util.*

data class SpendingInsight(
    val category: String,
    val amount: Double,
    val percentage: Float,
    val trend: String // "up", "down", "stable"
)

object SpendingAnalyzer {
    fun analyze(transactions: List<Transaction>): List<SpendingInsight> {
        if (transactions.isEmpty()) return emptyList()

        val totalSpent = transactions.filter { it.isDebit }.sumOf { it.amount }
        val categoryGroups = transactions.filter { it.isDebit }.groupBy { it.category }

        return categoryGroups.map { (category, list) ->
            val categoryTotal = list.sumOf { it.amount }
            SpendingInsight(
                category = category,
                amount = categoryTotal,
                percentage = (categoryTotal / totalSpent).toFloat(),
                trend = "stable" // This would require historical comparison in a real app
            )
        }.sortedByDescending { it.amount }
    }

    fun detectOverspending(insights: List<SpendingInsight>, limit: Double): List<String> {
        val warnings = mutableListOf<String>()
        insights.forEach { insight ->
            if (insight.percentage > 0.4f) {
                warnings.add("You're spending ${ (insight.percentage * 100).toInt() }% of your money on ${insight.category}. Maybe slow down? 🛑")
            }
        }
        return warnings
    }
}
