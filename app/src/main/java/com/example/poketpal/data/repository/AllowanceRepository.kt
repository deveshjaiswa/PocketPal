package com.example.poketpal.data.repository

import com.example.poketpal.model.Allowance
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AllowanceRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val allowanceCollection = firestore.collection("allowances")

    suspend fun saveAllowance(allowance: Allowance) {
        val docRef = if (allowance.id.isEmpty()) {
            allowanceCollection.document()
        } else {
            allowanceCollection.document(allowance.id)
        }
        val finalAllowance = if (allowance.id.isEmpty()) allowance.copy(id = docRef.id) else allowance
        docRef.set(finalAllowance).await()
    }

    suspend fun getAllowanceForChild(childId: String): Allowance? {
        return allowanceCollection
            .whereEqualTo("childId", childId)
            .get()
            .await()
            .toObjects(Allowance::class.java)
            .firstOrNull()
    }

    suspend fun getAllActiveAllowances(): List<Allowance> {
        return allowanceCollection
            .whereEqualTo("active", true)
            .get()
            .await()
            .toObjects(Allowance::class.java)
    }
}
