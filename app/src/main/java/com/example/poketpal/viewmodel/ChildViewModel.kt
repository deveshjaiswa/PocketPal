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

data class ChildUiState(
    val user: User? = null,
    val wallet: Wallet? = null,
    val goals: List<Goal> = emptyList(),
    val recentTransactions: List<Transaction> = emptyList(),
    val dailyTip: String = "Save ₹20 today to reach your 'New Cycle' goal 2 days early!",
    val isLoading: Boolean = false
)

@HiltViewModel
class ChildViewModel @Inject constructor(
    private val walletRepository: WalletRepository,
    private val transactionRepository: TransactionRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChildUiState())
    val uiState: StateFlow<ChildUiState> = _uiState.asStateFlow()

    init {
        loadChildData("child_123")
    }

    private fun loadChildData(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Collect Wallet real-time
            launch {
                walletRepository.getWalletStream(userId).collect { wallet ->
                    _uiState.value = _uiState.value.copy(wallet = wallet)
                }
            }

            // Collect Transactions real-time
            launch {
                transactionRepository.getTransactionsStream(userId).collect { transactions ->
                    _uiState.value = _uiState.value.copy(recentTransactions = transactions.take(5))
                }
            }

            // Mocking User & Goals
            val mockUser = User(
                uid = userId, 
                name = "Alex", 
                xp = 750, 
                level = 8, 
                avatarUrl = ""
            )
            val mockGoals = listOf(
                Goal(id = "1", title = "New Bicycle", targetAmount = 5000.0, currentAmount = 1200.0),
                Goal(id = "2", title = "Gaming Console", targetAmount = 30000.0, currentAmount = 5000.0)
            )

            _uiState.value = _uiState.value.copy(
                user = mockUser,
                goals = mockGoals,
                isLoading = false
            )
        }
    }
}
