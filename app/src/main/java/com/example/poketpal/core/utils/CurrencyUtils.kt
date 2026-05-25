package com.example.poketpal.core.utils

import java.text.NumberFormat
import java.util.*

object CurrencyUtils {
    fun formatCurrency(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        return format.format(amount)
    }
}
