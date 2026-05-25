package com.example.poketpal.data.repository

import com.example.poketpal.model.Reward

class RewardRepository {
    suspend fun getAvailableRewards(): List<Reward> {
        return emptyList()
    }
}
