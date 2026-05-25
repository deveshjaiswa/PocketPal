package com.example.poketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.example.poketpal.data.repository.AllowanceRepository
import com.example.poketpal.model.Allowance
import com.example.poketpal.worker.AllowanceWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class AllowanceUiState(
    val allowance: Allowance? = null,
    val isLoading: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class AllowanceViewModel @Inject constructor(
    private val allowanceRepository: AllowanceRepository,
    private val workManager: WorkManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AllowanceUiState())
    val uiState: StateFlow<AllowanceUiState> = _uiState.asStateFlow()

    fun loadAllowance(childId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val allowance = allowanceRepository.getAllowanceForChild(childId)
            _uiState.value = _uiState.value.copy(allowance = allowance, isLoading = false)
        }
    }

    fun saveAllowance(
        parentId: String,
        childId: String,
        amount: Double,
        frequency: String,
        isActive: Boolean
    ) {
        viewModelScope.launch {
            val currentAllowance = _uiState.value.allowance ?: Allowance(
                parentId = parentId,
                childId = childId
            )
            val updatedAllowance = currentAllowance.copy(
                amount = amount,
                frequency = frequency,
                isActive = isActive
            )
            allowanceRepository.saveAllowance(updatedAllowance)
            
            if (isActive) {
                scheduleAllowanceWork(childId, frequency)
            } else {
                cancelAllowanceWork(childId)
            }
            
            _uiState.value = _uiState.value.copy(
                allowance = updatedAllowance,
                message = "Allowance saved successfully"
            )
        }
    }

    private fun scheduleAllowanceWork(childId: String, frequency: String) {
        val workRequest = PeriodicWorkRequestBuilder<AllowanceWorker>(
            when (frequency) {
                "daily" -> 1
                "weekly" -> 7
                else -> 30
            }, TimeUnit.DAYS
        )
            .setInputData(workDataOf("childId" to childId))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()

        workManager.enqueueUniquePeriodicWork(
            "allowance_$childId",
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    private fun cancelAllowanceWork(childId: String) {
        workManager.cancelUniqueWork("allowance_$childId")
    }
}
