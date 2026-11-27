package com.example.todolist.activities

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.os.Build
import android.content.pm.PackageManager
import android.view.View
import android.widget.*
import android.graphics.Color
import com.example.todolist.database.TaskRepository
import com.example.todolist.models.Task
import com.example.todolist.utils.ReminderScheduler
import com.example.todolist.utils.ThemeHelper
import com.example.todolist.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskActivity : Activity() {

    private val reminderCalendar = Calendar.getInstance()

    private var reminderDateSelected = false
    private var reminderTimeSelected = false
    private var selectedCategory = "Study"

    private lateinit var reminderOptions: LinearLayout
    private lateinit var reminderText: TextView
    private lateinit var reminderDateButton: Button
    private lateinit var reminderTimeButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        ThemeHelper.applyTheme(this)

        val dark = ThemeHelper.isDarkMode(this)

        // Notification permission
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                100
            )
        }

        val titleInput = findViewById<EditText>(R.id.etTitle)
        val descriptionInput = findViewById<EditText>(R.id.etDescription)
        val dateInput = findViewById<EditText>(R.id.etDate)
        val saveButton = findViewById<Button>(R.id.btnSave)

        val reminderSwitch = findViewById<Switch>(R.id.switchReminder)

        reminderOptions = findViewById(R.id.reminderOptions)
        reminderDateButton = findViewById(R.id.btnReminderDate)
        reminderTimeButton = findViewById(R.id.btnReminderTime)
        reminderText = findViewById(R.id.tvReminder)

        // Back button
        findViewById<TextView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Task date picker
        dateInput.setOnClickListener {
            val today = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    dateInput.setText(
                        "%02d/%02d/%04d".format(day, month + 1, year)
                    )
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Category cards
        val categoryCards = mapOf(
            "Study" to findViewById<TextView>(R.id.categoryStudy),
            "Work" to findViewById<TextView>(R.id.categoryWork),
            "Home" to findViewById<TextView>(R.id.categoryHome),
            "Health" to findViewById<TextView>(R.id.categoryHealth),
            "Personal" to findViewById<TextView>(R.id.categoryPersonal),
            "Others" to findViewById<TextView>(R.id.categoryOthers)
        )

        val categoryColors = mapOf(
            "Study" to Color.rgb(220, 229, 255),
            "Work" to Color.rgb(217, 238, 255),
            "Home" to Color.rgb(221, 245, 229),
            "Health" to Color.rgb(255, 224, 234),
            "Personal" to Color.rgb(255, 240, 204),
            "Others" to Color.rgb(232, 223, 255)
        )

        fun updateCategorySelection() {

            categoryCards.forEach { (category, card) ->

                val color = if (dark) {
                    Color.rgb(57, 39, 83)
                } else {
                    categoryColors[category] ?: Color.WHITE
                }

                card.setBackgroundColor(color)

                if (category == selectedCategory) {
                    card.setBackgroundColor(
                        if (dark) Color.rgb(118, 80, 184)
                        else Color.rgb(190, 164, 239)
                    )
                }

                card.setTextColor(
                    if (dark) Color.WHITE
                    else Color.rgb(48, 35, 78)
                )
            }
        }

        categoryCards.forEach { (category, card) ->

            card.setOnClickListener {
                selectedCategory = category
                updateCategorySelection()
            }
        }

        updateCategorySelection()

        // Reminder switch
        reminderSwitch.setOnCheckedChangeListener { _, isChecked ->

            if (isChecked) {
                reminderOptions.visibility = View.VISIBLE
                reminderText.visibility = View.VISIBLE
                reminderText.text = "Select reminder date and time"
            } else {
                reminderOptions.visibility = View.GONE
                reminderText.visibility = View.GONE

                reminderDateSelected = false
                reminderTimeSelected = false

                reminderDateButton.text = "📅 Select Date"
                reminderTimeButton.text = "🕒 Select Time"
            }
        }

        // Reminder date picker
        reminderDateButton.setOnClickListener {

            val today = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->

                    reminderCalendar.set(Calendar.YEAR, year)
                    reminderCalendar.set(Calendar.MONTH, month)
                    reminderCalendar.set(Calendar.DAY_OF_MONTH, day)

                    reminderDateSelected = true

                    reminderDateButton.text =
                        "%02d/%02d/%04d".format(day, month + 1, year)

                    updateReminderText()
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Reminder time picker
        reminderTimeButton.setOnClickListener {

            val currentTime = Calendar.getInstance()

            TimePickerDialog(
                this,
                { _, hour, minute ->

                    reminderCalendar.set(Calendar.HOUR_OF_DAY, hour)
                    reminderCalendar.set(Calendar.MINUTE, minute)
                    reminderCalendar.set(Calendar.SECOND, 0)
                    reminderCalendar.set(Calendar.MILLISECOND, 0)

                    reminderTimeSelected = true

                    reminderTimeButton.text =
                        "%02d:%02d".format(hour, minute)

                    updateReminderText()
                },
                currentTime.get(Calendar.HOUR_OF_DAY),
                currentTime.get(Calendar.MINUTE),
                false
            ).show()
        }

        // Save task
        saveButton.setOnClickListener {

            val title = titleInput.text.toString().trim()

            if (title.isEmpty()) {
                titleInput.error = "Enter task title"
                return@setOnClickListener
            }

            if (reminderSwitch.isChecked &&
                (!reminderDateSelected || !reminderTimeSelected)
            ) {
                Toast.makeText(
                    this,
                    "Select both reminder date and time",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val reminderTime = if (reminderSwitch.isChecked) {
                reminderCalendar.timeInMillis
            } else {
                0L
            }

            if (reminderTime != 0L &&
                reminderTime <= System.currentTimeMillis()
            ) {
                Toast.makeText(
                    this,
                    "Select a future reminder time",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val task = Task(
                title = title,
                description = descriptionInput.text.toString(),
                category = selectedCategory,
                date = dateInput.text.toString(),
                reminderTime = reminderTime
            )

            val repository = TaskRepository(this)
            val result = repository.addTask(task)

            if (result != -1L) {

                if (reminderTime != 0L) {
                    ReminderScheduler(this).scheduleReminder(
                        result.toInt(),
                        title,
                        reminderTime
                    )
                }

                Toast.makeText(
                    this,
                    if (reminderTime != 0L)
                        "Task Saved! Reminder Scheduled"
                    else
                        "Task Saved!",
                    Toast.LENGTH_LONG
                ).show()

                finish()

            } else {
                Toast.makeText(
                    this,
                    "Failed to save task",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateReminderText() {

        if (reminderDateSelected && reminderTimeSelected) {

            val formatter = SimpleDateFormat(
                "dd/MM/yyyy hh:mm a",
                Locale.getDefault()
            )

            reminderText.text =
                "Reminder: ${formatter.format(reminderCalendar.time)}"

        } else if (reminderDateSelected) {

            reminderText.text = "Date selected. Please select time."

        } else if (reminderTimeSelected) {

            reminderText.text = "Time selected. Please select date."
        }
    }
}
