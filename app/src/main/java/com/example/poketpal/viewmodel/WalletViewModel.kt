package com.example.poketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketpal.data.repository.WalletRepository
import com.example.poketpal.data.repository.TransactionRepository
import com.example.poketpal.model.Transaction
import com.example.poketpal.model.Wallet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WalletUiState(
    val wallet: Wallet? = null,
    val transactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = false,
    val selectedCategory: String = "All",
    val searchQuery: String = ""
)

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val walletRepository: WalletRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WalletUiState())
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    init {
        loadWalletData("child_123")
    }

    private fun loadWalletData(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Collect real-time wallet balance
            launch {
                walletRepository.getWalletStream(userId).collect { wallet ->
                    _uiState.value = _uiState.value.copy(wallet = wallet)
                }
            }

            // Collect real-time transaction history
            launch {
                transactionRepository.getTransactionsStream(userId).collect { transactions ->
                    _uiState.value = _uiState.value.copy(
                        transactions = transactions,
                        isLoading = false
                    )
                    applyFilters()
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        applyFilters()
    }

    fun filterByCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        applyFilters()
    }

    private fun applyFilters() {
        val currentState = _uiState.value
        var filtered = currentState.transactions

        if (currentState.selectedCategory != "All") {
            filtered = filtered.filter { it.category == currentState.selectedCategory }
        }

        if (currentState.searchQuery.isNotEmpty()) {
            filtered = filtered.filter { 
                it.title.contains(currentState.searchQuery, ignoreCase = true) ||
                it.note.contains(currentState.searchQuery, ignoreCase = true)
            }
        }

        _uiState.value = _uiState.value.copy(filteredTransactions = filtered)
    }

    fun getMonthlySpending(): Double {
        return _uiState.value.transactions
            .filter { it.isDebit }
            .sumOf { it.amount }
    }
}
