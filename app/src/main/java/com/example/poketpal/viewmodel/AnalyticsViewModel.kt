package com.example.poketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketpal.data.repository.TransactionRepository
import com.example.poketpal.data.repository.WalletRepository
import com.example.poketpal.data.repository.GoalRepository
import com.example.poketpal.ai.recommendations.*
import com.example.poketpal.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.poketpal.data.repository.TaskRepository

enum class AnalyticsPeriod { WEEKLY, MONTHLY }

data class AnalyticsUiState(
    val selectedPeriod: AnalyticsPeriod = AnalyticsPeriod.WEEKLY,
    val insights: List<SpendingInsight> = emptyList(),
    val budget: List<CategoryBudget> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val warnings: List<String> = emptyList(),
    val spendingHistory: List<Float> = emptyList(),
    val savingsHistory: List<Float> = emptyList(),
    val goalCompletionRate: Float = 0f,
    val taskCompletionRate: Float = 0f,
    val isLoading: Boolean = false
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val walletRepository: WalletRepository,
    private val transactionRepository: TransactionRepository,
    private val goalRepository: GoalRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        loadAnalytics("child_123")
    }

    fun setPeriod(period: AnalyticsPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
    }

    private fun loadAnalytics(userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            combine(
                walletRepository.getWalletStream(userId),
                transactionRepository.getTransactionsStream(userId),
                goalRepository.getGoalsStream(userId),
                taskRepository.getTasksStream(userId)
            ) { wallet, transactions, goals, tasks ->
                val insights = SpendingAnalyzer.analyze(transactions)
                val recommendations = SavingRecommendationEngine.generateTips(wallet, insights, goals)
                val budget = BudgetPlanner.plan(500.0, insights)
                val warnings = SpendingAnalyzer.detectOverspending(insights, 0.0)
                
                val completedGoals = goals.count { it.isCompleted }
                val goalRate = if (goals.isNotEmpty()) completedGoals.toFloat() / goals.size else 0f
                
                val completedTasks = tasks.count { it.isCompleted }
                val taskRate = if (tasks.isNotEmpty()) completedTasks.toFloat() / tasks.size else 0f

                AnalyticsUiState(
                    insights = insights,
                    recommendations = recommendations,
                    budget = budget,
                    warnings = warnings,
                    spendingHistory = listOf(0.4f, 0.7f, 0.3f, 0.9f, 0.5f, 0.2f, 0.8f), // Mock
                    savingsHistory = listOf(0.2f, 0.5f, 0.6f, 0.4f, 0.8f, 0.9f, 1.0f), // Mock
                    goalCompletionRate = goalRate,
                    taskCompletionRate = taskRate,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}
