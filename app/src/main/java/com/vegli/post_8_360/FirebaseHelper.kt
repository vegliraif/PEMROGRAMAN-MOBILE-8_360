package com.vegli.post_8_360

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.vegli.post_8_360.model.Task

object FirebaseHelper {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("tasks")

    fun addTask(task: Task, onComplete: (Boolean, String?) -> Unit) {
        val docRef = collection.document()
        task.id = docRef.id
        docRef.set(task)
            .addOnSuccessListener { onComplete(true, null) }
            .addOnFailureListener { e -> onComplete(false, e.message) }
    }

    fun updateTask(task: Task, onComplete: (Boolean, String?) -> Unit) {
        if (task.id.isEmpty()) {
            onComplete(false, "Invalid id")
            return
        }
        collection.document(task.id).set(task)
            .addOnSuccessListener { onComplete(true, null) }
            .addOnFailureListener { e -> onComplete(false, e.message) }
    }

    fun deleteTask(taskId: String, onComplete: (Boolean, String?) -> Unit) {
        if (taskId.isEmpty()) {
            onComplete(false, "Invalid id")
            return
        }
        collection.document(taskId).delete()
            .addOnSuccessListener { onComplete(true, null) }
            .addOnFailureListener { e -> onComplete(false, e.message) }
    }


    fun listenTasks(onChange: (List<Task>) -> Unit): ListenerRegistration {
        return collection.orderBy("title")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onChange(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val t = doc.toObject(Task::class.java)
                    t?.apply { id = doc.id }
                } ?: emptyList()
                onChange(list)
            }
    }
}
