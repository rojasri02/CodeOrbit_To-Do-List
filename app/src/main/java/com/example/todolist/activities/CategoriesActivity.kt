package com.example.todolist.activities

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import com.example.todolist.R
import com.example.todolist.database.TaskRepository
import com.example.todolist.utils.ThemeHelper

class CategoriesActivity : Activity() {

    private lateinit var repository: TaskRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_categories)

        ThemeHelper.applyTheme(this)

        repository = TaskRepository(this)

        findViewById<TextView>(R.id.btnBackCategories)
            .setOnClickListener {
                finish()
            }

        displayCategoryCounts()
    }

    override fun onResume() {
        super.onResume()

        if (::repository.isInitialized) {
            ThemeHelper.applyTheme(this)
            displayCategoryCounts()
        }
    }

    private fun displayCategoryCounts() {

        val tasks = repository.getAllTasks()

        findViewById<TextView>(R.id.studyCount).text =
            tasks.count { it.category == "Study" }.toString()

        findViewById<TextView>(R.id.workCount).text =
            tasks.count { it.category == "Work" }.toString()

        findViewById<TextView>(R.id.healthCount).text =
            tasks.count { it.category == "Health" }.toString()

        findViewById<TextView>(R.id.personalCount).text =
            tasks.count { it.category == "Personal" }.toString()

        findViewById<TextView>(R.id.homeCount).text =
            tasks.count { it.category == "Home" }.toString()

        findViewById<TextView>(R.id.othersCount).text =
            tasks.count { it.category == "Others" }.toString()
    }
}
