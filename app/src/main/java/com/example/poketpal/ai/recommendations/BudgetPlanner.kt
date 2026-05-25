package com.example.poketpal.ai.recommendations

data class CategoryBudget(
    val category: String,
    val suggestedAmount: Double,
    val currentSpending: Double
)

object BudgetPlanner {
    fun plan(income: Double, insights: List<SpendingInsight>): List<CategoryBudget> {
        // Simple rule of thumb: 50/30/20 adapted for kids
        // 50% Savings/Goals, 30% Needs/Fun, 20% Buffer
        
        val targetSavings = income * 0.5
        val targetFun = income * 0.3
        
        return insights.map { insight ->
            val suggested = if (insight.category == "Learning" || insight.category == "Essentials") {
                income * 0.1 // Just an example
            } else {
                targetFun / insights.size
            }
            CategoryBudget(
                category = insight.category,
                suggestedAmount = suggested,
                currentSpending = insight.amount
            )
        }
    }
}
