package com.example.poketpal.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.poketpal.data.repository.AllowanceRepository
import com.example.poketpal.data.repository.TransactionRepository
import com.example.poketpal.data.repository.WalletRepository
import com.example.poketpal.model.Transaction
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.Calendar

@HiltWorker
class AllowanceWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val allowanceRepository: AllowanceRepository,
    private val walletRepository: WalletRepository,
    private val transactionRepository: TransactionRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val childId = inputData.getString("childId") ?: return Result.failure()
        
        val allowance = allowanceRepository.getAllowanceForChild(childId)
            ?: return Result.failure()

        if (!allowance.isActive) return Result.success()

        // Update Wallet Balance
        walletRepository.updateBalance(childId, allowance.amount)

        // Record Transaction
        val transaction = Transaction(
            amount = allowance.amount,
            title = "Pocket Money",
            description = "Daily Pocket Money",
            senderId = allowance.parentId,
            receiverId = allowance.childId,
            type = "allowance",
            category = "Allowance",
            isDebit = false,
            timestamp = System.currentTimeMillis()
        )
        transactionRepository.addTransaction(transaction)

        // Update Next Grant Date
        val nextDate = calculateNextGrantDate(allowance.frequency)
        allowanceRepository.saveAllowance(allowance.copy(nextGrantDate = nextDate))

        return Result.success()
    }

    private fun calculateNextGrantDate(frequency: String): Long {
        val calendar = Calendar.getInstance()
        when (frequency) {
            "daily" -> calendar.add(Calendar.DAY_OF_YEAR, 1)
            "weekly" -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
            "monthly" -> calendar.add(Calendar.MONTH, 1)
        }
        return calendar.timeInMillis
    }
}
