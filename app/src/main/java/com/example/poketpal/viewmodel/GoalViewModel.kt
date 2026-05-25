package com.example.poketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketpal.data.repository.GoalRepository
import com.example.poketpal.model.Goal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.ceil

data class GoalUiState(
    val goals: List<Goal> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class GoalViewModel @Inject constructor(
    private val goalRepository: GoalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalUiState())
    val uiState: StateFlow<GoalUiState> = _uiState.asStateFlow()

    init {
        loadGoals("child_123")
    }

    private fun loadGoals(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            goalRepository.getGoalsStream(userId).collect { goals ->
                _uiState.value = _uiState.value.copy(goals = goals, isLoading = false)
            }
        }
    }

    fun addGoal(title: String, target: Double, autoSave: Double) {
        viewModelScope.launch {
            val newGoal = Goal(
                userId = "child_123",
                title = title,
                targetAmount = target,
                autoSaveAmount = autoSave
            )
            goalRepository.addGoal(newGoal)
        }
    }

    fun saveToGoal(goalId: String, amount: Double) {
        viewModelScope.launch {
            goalRepository.updateGoalProgress(goalId, amount)
        }
    }

    fun calculatePrediction(goal: Goal): String {
        val remaining = goal.targetAmount - goal.currentAmount
        if (remaining <= 0) return "Goal achieved! 🎉"
        
        // Mocking average weekly saving rate as ₹100
        val weeklySavings = 100.0 
        val weeks = ceil(remaining / weeklySavings).toInt()
        
        return when {
            weeks == 1 -> "About 1 week left"
            weeks < 4 -> "About $weeks weeks left"
            else -> "About ${ceil(weeks / 4.0).toInt()} months left"
        }
    }
}
