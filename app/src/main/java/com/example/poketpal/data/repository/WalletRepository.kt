package com.example.poketpal.data.repository

import com.example.poketpal.data.local.dao.WalletDao
import com.example.poketpal.data.local.entities.WalletEntity
import com.example.poketpal.model.Wallet
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val walletDao: WalletDao
) {
    private val walletCollection = firestore.collection("wallets")

    fun getWalletStream(userId: String): Flow<Wallet> {
        return walletDao.getWalletByUserId(userId)
            .map { entity -> 
                entity?.let { Wallet(it.userId, it.balance) } ?: Wallet(userId, 0.0)
            }
            .onStart { syncRemoteWallet(userId) }
    }

    private suspend fun syncRemoteWallet(userId: String) {
        try {
            val snapshot = walletCollection.document(userId).get().await()
            snapshot.toObject(Wallet::class.java)?.let { remoteWallet ->
                walletDao.insertWallet(WalletEntity(remoteWallet.userId, remoteWallet.balance, 0.0))
            }
        } catch (e: Exception) {
            // Silently fail, local DB still provides data
        }
    }

    suspend fun updateBalance(userId: String, amount: Double) {
        val docRef = walletCollection.document(userId)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val currentBalance = snapshot.getDouble("balance") ?: 0.0
            val newBalance = currentBalance + amount
            transaction.update(docRef, "balance", newBalance)
            newBalance
        }.await()

        val currentLocal = walletDao.getWalletByUserId(userId).first()
        val updatedLocal = (currentLocal?.balance ?: 0.0) + amount
        walletDao.insertWallet(WalletEntity(userId, updatedLocal, 0.0))
    }
}
