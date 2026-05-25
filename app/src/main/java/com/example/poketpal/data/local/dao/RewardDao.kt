package com.example.poketpal.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.poketpal.data.local.entities.RewardEntity

@Dao
interface RewardDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReward(reward: RewardEntity)

    @Query("SELECT * FROM rewards")
    suspend fun getAllRewards(): List<RewardEntity>
}
