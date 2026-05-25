package com.example.poketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketpal.data.repository.WalletRepository
import com.example.poketpal.data.repository.TransactionRepository
import com.example.poketpal.data.repository.TaskRepository
import com.example.poketpal.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChildData(
    val user: User,
    val wallet: Wallet,
    val pendingRequests: List<Transaction>,
    val activeTasks: List<Task>
)

data class ParentUiState(
    val children: List<ChildData> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ParentViewModel @Inject constructor(
    private val walletRepository: WalletRepository,
    private val transactionRepository: TransactionRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ParentUiState())
    val uiState: StateFlow<ParentUiState> = _uiState.asStateFlow()

    init {
        loadParentDashboardData()
    }

    private fun loadParentDashboardData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Mocking data fetch for the parent
            // In a real app, we would fetch children linked to this parent UID
            val mockChildId = "child_123"
            
            launch {
                walletRepository.getWalletStream(mockChildId).collect { wallet ->
                    updateChildWallet(mockChildId, wallet)
                }
            }

            // Fetch pending requests and tasks
            // Simplified for the dashboard
            val childUser = User(uid = mockChildId, name = "Alex", role = "child", xp = 450, level = 5)
            val initialChildData = ChildData(
                user = childUser,
                wallet = Wallet(userId = mockChildId, balance = 1250.0),
                pendingRequests = emptyList(),
                activeTasks = emptyList()
            )
            
            _uiState.value = _uiState.value.copy(
                children = listOf(initialChildData),
                isLoading = false
            )
        }
    }

    private fun updateChildWallet(childId: String, wallet: Wallet) {
        val updatedChildren = _uiState.value.children.map {
            if (it.user.uid == childId) it.copy(wallet = wallet) else it
        }
        _uiState.value = _uiState.value.copy(children = updatedChildren)
    }

    fun approveRequest(transactionId: String) {
        viewModelScope.launch {
            // Update transaction status in Firestore
            // Update child wallet balance
            val childId = "child_123"
            val request = _uiState.value.children.firstOrNull()?.pendingRequests?.find { it.id == transactionId }
            request?.let {
                walletRepository.updateBalance(childId, it.amount)
                // transactionRepository.updateTransactionStatus(transactionId, "completed")
            }
        }
    }

    fun rejectRequest(transactionId: String) {
        viewModelScope.launch {
            // transactionRepository.updateTransactionStatus(transactionId, "rejected")
        }
    }

    fun approveTask(task: Task) {
        viewModelScope.launch {
            taskRepository.approveTask(task.id)
            walletRepository.updateBalance(task.assignedTo, task.rewardAmount)
        }
    }

    fun toggleWalletFreeze(childId: String, isFrozen: Boolean) {
        viewModelScope.launch {
            // Update wallet in repository
        }
    }

    fun updateSpendingLimit(childId: String, limit: Double) {
        viewModelScope.launch {
            // Update user spending limit
        }
    }
}
