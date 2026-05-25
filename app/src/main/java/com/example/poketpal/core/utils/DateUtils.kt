package com.example.poketpal.core.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    fun formatLongToDate(timestamp: Long): String {
        val date = Date(timestamp)
        val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return format.format(date)
    }
}
