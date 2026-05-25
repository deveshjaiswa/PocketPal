package com.example.poketpal.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.poketpal.data.local.dao.*
import com.example.poketpal.data.local.entities.*

@Database(
    entities = [
        UserEntity::class,
        WalletEntity::class,
        TaskEntity::class,
        RewardEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun walletDao(): WalletDao
    abstract fun taskDao(): TaskDao
    abstract fun rewardDao(): RewardDao
}
