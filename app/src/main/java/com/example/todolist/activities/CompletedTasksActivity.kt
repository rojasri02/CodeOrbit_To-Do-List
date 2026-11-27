package com.example.todolist.activities

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import com.example.todolist.R
import com.example.todolist.database.TaskRepository
import com.example.todolist.utils.ThemeHelper

class CompletedTasksActivity : Activity() {

    private lateinit var repository: TaskRepository
    private lateinit var completedList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_completed_tasks)

        ThemeHelper.applyTheme(this)

        repository = TaskRepository(this)

        completedList = findViewById(R.id.completedTaskList)

        findViewById<TextView>(R.id.btnBackCompleted)
            .setOnClickListener {
                finish()
            }

        findViewById<Button>(R.id.btnAddMoreTasks)
            .setOnClickListener {
                startActivity(
                    Intent(this, AddTaskActivity::class.java)
                )
            }

        displayCompletedTasks()
    }

    override fun onResume() {
        super.onResume()

        if (::repository.isInitialized) {
            ThemeHelper.applyTheme(this)
            displayCompletedTasks()
        }
    }

    private fun displayCompletedTasks() {

        val dark = ThemeHelper.isDarkMode(this)

        val backgroundColor = if (dark) {
            Color.rgb(36, 22, 61)
        } else {
            Color.rgb(245, 233, 255)
        }

        val cardColor = if (dark) {
            Color.rgb(57, 39, 83)
        } else {
            Color.WHITE
        }

        val textColor = if (dark) {
            Color.WHITE
        } else {
            Color.rgb(48, 35, 78)
        }

        completedList.removeAllViews()

        val completedTasks = repository.getAllTasks()
            .filter { it.isCompleted }

        val countText = findViewById<TextView>(
            R.id.tvCompletedCount
        )

        val panda = findViewById<ImageView>(
            R.id.imgCompletedPanda
        )

        val message = findViewById<TextView>(
            R.id.tvCompletedMessage
        )

        val subtitle = findViewById<TextView>(
            R.id.tvCompletedSubtitle
        )

        val addButton = findViewById<Button>(
            R.id.btnAddMoreTasks
        )

        countText.text = "${completedTasks.size} tasks completed"
        countText.setTextColor(textColor)

        message.setTextColor(textColor)
        subtitle.setTextColor(textColor)

        if (completedTasks.isEmpty()) {

            message.text = "You're all caught up!"
            subtitle.text = "No completed tasks yet."
            addButton.text = "Let's add some tasks ✨"

        } else {

            message.text = "Yay! You're doing great! 💜"
            subtitle.text = "Look at everything you've completed!"

            addButton.text = "Add More Tasks ✨"

            for (task in completedTasks) {

                val card = LinearLayout(this)

                card.orientation = LinearLayout.VERTICAL
                card.setPadding(16, 14, 16, 14)
                card.setBackgroundColor(cardColor)

                val title = TextView(this)

                title.text = "✓  ${task.title}"
                title.textSize = 16f
                title.setTextColor(textColor)

                val details = TextView(this)

                details.text = "${task.category} | ${task.date}"
                details.textSize = 12f

                details.setTextColor(
                    if (dark) Color.rgb(211, 190, 245)
                    else Color.rgb(128, 96, 197)
                )

                card.addView(title)
                card.addView(details)

                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

                params.setMargins(0, 5, 0, 5)

                completedList.addView(card, params)
            }
        }

        panda.visibility = View.VISIBLE
        message.visibility = View.VISIBLE
        subtitle.visibility = View.VISIBLE
        addButton.visibility = View.VISIBLE
    }
}
