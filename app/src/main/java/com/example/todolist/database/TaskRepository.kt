package com.example.todolist.database

import android.content.ContentValues
import android.content.Context
import com.example.todolist.models.Task

class TaskRepository(context: Context) {

    private val dbHelper = TaskDatabase(context)

    // Add New Task
    fun addTask(task: Task): Long {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put("title", task.title)
            put("description", task.description)
            put("category", task.category)
            put("date", task.date)
            put("isCompleted", if (task.isCompleted) 1 else 0)
            put("reminderTime", task.reminderTime)
        }

        return db.insert("tasks", null, values)
    }

    // Get All Tasks
    fun getAllTasks(): List<Task> {
        val db = dbHelper.readableDatabase
        val taskList = mutableListOf<Task>()

        val cursor = db.rawQuery("SELECT * FROM tasks", null)

        while (cursor.moveToNext()) {
            taskList.add(
                Task(
                    id = cursor.getInt(0),
                    title = cursor.getString(1),
                    description = cursor.getString(2) ?: "",
                    category = cursor.getString(3) ?: "Personal",
                    date = cursor.getString(4) ?: "",
                    isCompleted = cursor.getInt(5) == 1,
                    reminderTime = cursor.getLong(6)
                )
            )
        }

        cursor.close()
        return taskList
    }

    // Update Task Completion Status
    fun updateTaskStatus(id: Int, completed: Boolean): Int {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put("isCompleted", if (completed) 1 else 0)
        }

        return db.update(
            "tasks",
            values,
            "id=?",
            arrayOf(id.toString())
        )
    }

    // Delete Task
    fun deleteTask(id: Int): Int {
        val db = dbHelper.writableDatabase

        return db.delete(
            "tasks",
            "id=?",
            arrayOf(id.toString())
        )
    }

    // Edit Existing Task
    fun updateTask(task: Task): Int {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put("title", task.title)
            put("description", task.description)
            put("category", task.category)
            put("date", task.date)
            put("reminderTime", task.reminderTime)
        }

        return db.update(
            "tasks",
            values,
            "id=?",
            arrayOf(task.id.toString())
        )
    }
}
