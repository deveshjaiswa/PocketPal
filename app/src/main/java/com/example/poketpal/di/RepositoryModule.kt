package com.example.poketpal.di

import com.example.poketpal.data.local.dao.WalletDao
import com.example.poketpal.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(auth: FirebaseAuth, firestore: FirebaseFirestore): AuthRepository {
        return AuthRepository(auth, firestore)
    }

    @Provides
    @Singleton
    fun provideWalletRepository(firestore: FirebaseFirestore, walletDao: WalletDao): WalletRepository {
        return WalletRepository(firestore, walletDao)
    }

    @Provides
    @Singleton
    fun provideTaskRepository(firestore: FirebaseFirestore): TaskRepository {
        return TaskRepository(firestore)
    }

    @Provides
    @Singleton
    fun provideGoalRepository(firestore: FirebaseFirestore): GoalRepository {
        return GoalRepository(firestore)
    }

    @Provides
    @Singleton
    fun provideTransactionRepository(firestore: FirebaseFirestore): TransactionRepository {
        return TransactionRepository(firestore)
    }

    @Provides
    @Singleton
    fun provideAllowanceRepository(firestore: FirebaseFirestore): AllowanceRepository {
        return AllowanceRepository(firestore)
    }
}
