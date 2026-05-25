package com.example.poketpal.utils

import com.example.poketpal.model.Wallet
import java.util.*

object AllowanceManager {
    fun shouldGrantAllowance(wallet: Wallet): Boolean {
        if (wallet.allowanceFrequency == "none" || wallet.dailyAllowance <= 0) return false
        
        val lastGrant = Calendar.getInstance().apply { timeInMillis = wallet.lastAllowanceDate }
        val now = Calendar.getInstance()
        
        return when (wallet.allowanceFrequency) {
            "daily" -> now.get(Calendar.DAY_OF_YEAR) != lastGrant.get(Calendar.DAY_OF_YEAR) || 
                       now.get(Calendar.YEAR) != lastGrant.get(Calendar.YEAR)
            "weekly" -> now.get(Calendar.WEEK_OF_YEAR) != lastGrant.get(Calendar.WEEK_OF_YEAR) ||
                        now.get(Calendar.YEAR) != lastGrant.get(Calendar.YEAR)
            else -> false
        }
    }
}
