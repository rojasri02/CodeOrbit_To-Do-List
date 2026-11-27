package com.example.todolist.models

data class Task(
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val category: String = "Personal",
    val date: String = "",
    val isCompleted: Boolean = false,
    val reminderTime: Long = 0L
)
