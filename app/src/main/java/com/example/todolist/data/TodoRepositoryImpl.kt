package com.example.todolist.data

import android.util.Log
import com.example.todolist.domain.Todo
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class TodoRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : TodoRepository {

    private val TAG = "TodoRepository"

    /** Gemini - início
     * Prompt: Insert/Update Todo with pre-generated IDs.
     * If id is null/empty, get a new doc reference from Firestore first.
     */
    override suspend fun insert(title: String, description: String?, id: String?) {
        val currentUser = auth.currentUser ?: return
        val collection = firestore.collection("todos")

        try {
            if (id.isNullOrEmpty()) {
                // Generate a new document reference to get the ID first
                val newDocRef = collection.document()
                val newTodo = Todo(
                    id = newDocRef.id, // Store the generated ID inside the object
                    title = title,
                    description = description,
                    isCompleted = false,
                    userId = currentUser.uid
                )
                Log.d(TAG, "Creating new task with ID: ${newDocRef.id}")
                newDocRef.set(newTodo).await()
            } else {
                // Update existing document
                Log.d(TAG, "Updating existing task: $id")
                collection.document(id).update(
                    mapOf(
                        "title" to title,
                        "description" to description
                    )
                ).await()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during insert/update", e)
            throw e
        }
    }
    /** Gemini - final */

    override suspend fun updateCompleted(id: String, isCompleted: Boolean) {
        try {
            Log.d(TAG, "Toggling completion for $id to $isCompleted")
            firestore.collection("todos").document(id)
                .update("completed", isCompleted) // Use the mapped property name
                .await()
        } catch (e: Exception) {
            Log.e(TAG, "Error updating completion status", e)
            throw e
        }
    }

    override suspend fun delete(id: String) {
        firestore.collection("todos").document(id).delete().await()
    }

    override fun getAll(): Flow<List<Todo>> {
        val userId = auth.currentUser?.uid ?: return emptyFlow()

        return firestore.collection("todos")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                Log.d(TAG, "Snapshot received. Document count: ${snapshot.size()}")
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject<Todo>()?.copy(id = doc.id)
                }
            }
    }

    override suspend fun getBy(id: String): Todo? {
        return try {
            val snapshot = firestore.collection("todos").document(id).get().await()
            snapshot.toObject<Todo>()?.copy(id = snapshot.id)
        } catch (e: Exception) {
            null
        }
    }
}