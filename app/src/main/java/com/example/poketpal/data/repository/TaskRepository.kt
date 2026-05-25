package com.example.poketpal.data.repository

import com.example.poketpal.model.Task
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val taskCollection = firestore.collection("tasks")

    fun getTasksStream(userId: String): Flow<List<Task>> = callbackFlow {
        val listener = taskCollection
            .whereEqualTo("assignedTo", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val tasks = snapshot?.toObjects(Task::class.java) ?: emptyList()
                trySend(tasks)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addTask(task: Task) {
        val docRef = taskCollection.document()
        taskCollection.document(docRef.id).set(task.copy(id = docRef.id)).await()
    }

    suspend fun markTaskCompleted(taskId: String) {
        taskCollection.document(taskId).update("isCompleted", true, "status", "completed").await()
    }

    suspend fun approveTask(taskId: String) {
        taskCollection.document(taskId).update("isApproved", true, "status", "approved").await()
    }
}
