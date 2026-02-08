package com.example.todolist.domain

import com.google.firebase.firestore.PropertyName

data class Todo(
    // Default values ensure a no-args constructor exists for Firestore
    var id: String = "",

    var title: String = "",

    var description: String? = null,

    // Mapping both getter and setter to "completed" to prevent field duplication
    @get:PropertyName("completed")
    @set:PropertyName("completed")
    var isCompleted: Boolean = false,

    var userId: String = ""
)