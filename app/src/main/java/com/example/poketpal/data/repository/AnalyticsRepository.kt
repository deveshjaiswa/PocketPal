package com.example.poketpal.data.repository

import com.example.poketpal.model.Analytics

class AnalyticsRepository {
    suspend fun getAnalytics(): Analytics {
        return Analytics()
    }
}
