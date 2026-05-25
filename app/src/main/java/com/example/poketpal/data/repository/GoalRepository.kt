package com.example.poketpal.data.repository

import com.example.poketpal.model.Goal
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoalRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val goalCollection = firestore.collection("goals")

    fun getGoalsStream(userId: String): Flow<List<Goal>> = callbackFlow {
        val listener = goalCollection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val goals = snapshot?.toObjects(Goal::class.java) ?: emptyList()
                trySend(goals)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addGoal(goal: Goal) {
        val docRef = goalCollection.document()
        goalCollection.document(docRef.id).set(goal.copy(id = docRef.id)).await()
    }

    suspend fun updateGoalProgress(goalId: String, amount: Double) {
        firestore.runTransaction { transaction ->
            val docRef = goalCollection.document(goalId)
            val snapshot = transaction.get(docRef)
            val currentAmount = snapshot.getDouble("currentAmount") ?: 0.0
            val targetAmount = snapshot.getDouble("targetAmount") ?: 0.0
            val newAmount = currentAmount + amount
            transaction.update(docRef, "currentAmount", newAmount)
            if (newAmount >= targetAmount) {
                transaction.update(docRef, "isCompleted", true)
            }
        }.await()
    }
}
