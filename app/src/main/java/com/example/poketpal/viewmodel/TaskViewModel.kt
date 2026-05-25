package com.example.poketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketpal.data.repository.TaskRepository
import com.example.poketpal.data.repository.WalletRepository
import com.example.poketpal.model.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val showRewardAnimation: Boolean = false,
    val earnedAmount: Double = 0.0,
    val earnedXp: Int = 0
)

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val walletRepository: WalletRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    init {
        loadTasks("child_123")
    }

    private fun loadTasks(userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            taskRepository.getTasksStream(userId).collect { tasks ->
                _uiState.update { it.copy(tasks = tasks, isLoading = false) }
            }
        }
    }

    fun completeTask(taskId: String) {
        viewModelScope.launch {
            taskRepository.markTaskCompleted(taskId)
        }
    }

    fun approveTask(task: Task) {
        viewModelScope.launch {
            taskRepository.approveTask(task.id)
            // Reward the child
            walletRepository.updateBalance(task.assignedTo, task.rewardAmount)
            
            // Logic to update XP could be here or in a separate UserProfileRepository
            
            _uiState.update { 
                it.copy(
                    showRewardAnimation = true,
                    earnedAmount = task.rewardAmount,
                    earnedXp = task.xpReward
                )
            }
        }
    }

    fun dismissReward() {
        _uiState.update { it.copy(showRewardAnimation = false) }
    }
}
