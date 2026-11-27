package com.example.todolist.activities

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Paint
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.Editable
import android.text.TextWatcher
import com.example.todolist.R
import com.example.todolist.database.TaskRepository
import com.example.todolist.utils.ThemeHelper

class MainActivity : Activity() {

    private lateinit var taskList: LinearLayout
    private lateinit var repository: TaskRepository
    private lateinit var searchTask: EditText
    private lateinit var categoryFilter: Spinner
    private lateinit var statusFilter: Spinner

    private lateinit var totalCount: TextView
    private lateinit var pendingCount: TextView
    private lateinit var completedCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ThemeHelper.applyTheme(this)

        repository = TaskRepository(this)

        taskList = findViewById(R.id.taskList)

        searchTask = findViewById(R.id.etSearchTask)
        categoryFilter = findViewById(R.id.spCategoryFilter)
        statusFilter = findViewById(R.id.spStatusFilter)

        totalCount = findViewById(R.id.totalTasksCount)
        pendingCount = findViewById(R.id.pendingTasksCount)
        completedCount = findViewById(R.id.completedTasksCount)

        findViewById<Button>(R.id.btnAddTask).setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }

        findViewById<Button>(R.id.btnCompletedTasks).setOnClickListener {
            startActivity(Intent(this, CompletedTasksActivity::class.java))
        }

        findViewById<Button>(R.id.btnCategories).setOnClickListener {
            startActivity(Intent(this, CategoriesActivity::class.java))
        }

        findViewById<Button>(R.id.btnCalendar).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }

        findViewById<Button>(R.id.btnMore).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        setupFilters()
        displayTasks()
    }

    private fun setupFilters() {

        val categories = arrayOf(
            "All Categories",
            "Study",
            "Work",
            "Personal",
            "Health",
            "Home",
            "Others"
        )

        val statuses = arrayOf(
            "All Tasks",
            "Pending",
            "Completed"
        )

        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        categoryAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        categoryFilter.adapter = categoryAdapter

        val statusAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            statuses
        )

        statusAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        statusFilter.adapter = statusAdapter

        categoryFilter.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    displayTasks()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        statusFilter.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    displayTasks()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        searchTask.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                displayTasks()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()

        if (::repository.isInitialized && ::totalCount.isInitialized) {
            ThemeHelper.applyTheme(this)
            displayTasks()
        }
    }

    private fun displayTasks() {

        val dark = ThemeHelper.isDarkMode(this)

        val allTasks = repository.getAllTasks()

        totalCount.text = "${allTasks.size} tasks"

        completedCount.text =
            allTasks.count { it.isCompleted }.toString()

        pendingCount.text =
            allTasks.count { !it.isCompleted }.toString()

        taskList.removeAllViews()

        val searchText = searchTask.text.toString().trim()

        val selectedCategory =
            categoryFilter.selectedItem?.toString() ?: "All Categories"

        val selectedStatus =
            statusFilter.selectedItem?.toString() ?: "All Tasks"

        val tasks = allTasks.filter { task ->

            val matchesSearch =
                task.title.contains(searchText, ignoreCase = true)

            val matchesCategory =
                selectedCategory == "All Categories" ||
                        task.category == selectedCategory

            val matchesStatus = when (selectedStatus) {
                "Pending" -> !task.isCompleted
                "Completed" -> task.isCompleted
                else -> true
            }

            matchesSearch && matchesCategory && matchesStatus
        }

        if (tasks.isEmpty()) {

            val emptyText = TextView(this)
            emptyText.text = "No tasks yet! Add your first task ♡"
            emptyText.textSize = 14f

            emptyText.setTextColor(
                if (dark) Color.WHITE
                else Color.rgb(48, 35, 78)
            )

            emptyText.setPadding(8, 20, 8, 20)
            taskList.addView(emptyText)

            return
        }

        for (task in tasks) {

            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            row.setPadding(8, 8, 8, 8)

            row.setBackgroundColor(
                if (dark) Color.rgb(57, 39, 83)
                else Color.rgb(255, 255, 255)
            )

            val checkBox = CheckBox(this)
            checkBox.text = task.title
            checkBox.textSize = 14f

            checkBox.setTextColor(
                if (dark) Color.WHITE
                else Color.rgb(48, 35, 78)
            )

            checkBox.isChecked = task.isCompleted

            if (task.isCompleted) {
                checkBox.paintFlags =
                    checkBox.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            }

            val details = TextView(this)
            details.text = "${task.category} | ${task.date}"
            details.textSize = 10f

            details.setTextColor(
                if (dark) Color.rgb(211, 190, 245)
                else Color.rgb(110, 85, 130)
            )

            val textLayout = LinearLayout(this)
            textLayout.orientation = LinearLayout.VERTICAL

            textLayout.addView(checkBox)
            textLayout.addView(details)

            row.addView(
                textLayout,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            val editButton = Button(this)
            editButton.text = "Edit"
            editButton.textSize = 9f

            editButton.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    if (dark) Color.rgb(118, 80, 184)
                    else Color.rgb(201, 139, 232)
                )

            editButton.setOnClickListener {
                val intent = Intent(this, EditTaskActivity::class.java)
                intent.putExtra("taskId", task.id)
                startActivity(intent)
            }

            val deleteButton = Button(this)
            deleteButton.text = "Delete"
            deleteButton.textSize = 9f

            deleteButton.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    if (dark) Color.rgb(118, 80, 184)
                    else Color.rgb(201, 139, 232)
                )

            deleteButton.setOnClickListener {

                repository.deleteTask(task.id)

                Toast.makeText(
                    this,
                    "Task Deleted",
                    Toast.LENGTH_SHORT
                ).show()

                displayTasks()
            }

            row.addView(editButton)
            row.addView(deleteButton)

            checkBox.setOnCheckedChangeListener { _, checked ->

                repository.updateTaskStatus(task.id, checked)
                displayTasks()
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, 5, 0, 5)

            taskList.addView(row, params)
        }
    }
}
