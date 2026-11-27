
package com.example.todolist.activities

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.*
import com.example.todolist.R
import com.example.todolist.database.TaskRepository
import com.example.todolist.models.Task
import com.example.todolist.utils.ReminderScheduler
import com.example.todolist.utils.ThemeHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditTaskActivity : Activity() {

    private lateinit var repository: TaskRepository
    private var taskId = 0

    private val reminderCalendar = Calendar.getInstance()
    private var reminderDateSelected = false
    private var reminderTimeSelected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_task)

        ThemeHelper.applyTheme(this)

        val dark = ThemeHelper.isDarkMode(this)

        val textColor = if (dark) Color.WHITE
        else Color.rgb(48, 35, 78)

        val buttonColor = if (dark) Color.rgb(118, 80, 184)
        else Color.rgb(201, 139, 232)

        repository = TaskRepository(this)
        taskId = intent.getIntExtra("taskId", 0)

        val titleInput = findViewById<EditText>(R.id.etEditTitle)
        val descriptionInput =
            findViewById<EditText>(R.id.etEditDescription)
        val categoryInput =
            findViewById<EditText>(R.id.etEditCategory)
        val dateInput = findViewById<EditText>(R.id.etEditDate)
        val saveButton = findViewById<Button>(R.id.btnUpdateTask)

        val task = repository.getAllTasks().find {
            it.id == taskId
        }

        if (task == null) {
            finish()
            return
        }

        titleInput.setText(task.title)
        descriptionInput.setText(task.description)
        categoryInput.setText(task.category)
        dateInput.setText(task.date)

        // Reminder controls
        val reminderDateButton = Button(this)
        reminderDateButton.text = "Select Reminder Date"

        val reminderTimeButton = Button(this)
        reminderTimeButton.text = "Select Reminder Time"

        val removeReminderButton = Button(this)
        removeReminderButton.text = "Remove Reminder"

        val reminderText = TextView(this)
        reminderText.textSize = 15f
        reminderText.setTextColor(textColor)

        // Style reminder buttons
        listOf(
            reminderDateButton,
            reminderTimeButton,
            removeReminderButton
        ).forEach {
            it.backgroundTintList =
                android.content.res.ColorStateList.valueOf(buttonColor)
        }

        // Add reminder controls to existing layout
        val root = findViewById<ViewGroup>(
            android.R.id.content
        ).getChildAt(0) as ViewGroup

        val container = root as? LinearLayout

        if (container != null) {
            val saveIndex = container.indexOfChild(saveButton)

            if (saveIndex >= 0) {
                container.addView(reminderDateButton, saveIndex)
                container.addView(reminderTimeButton, saveIndex + 1)
                container.addView(removeReminderButton, saveIndex + 2)
                container.addView(reminderText, saveIndex + 3)
            }
        }

        // Existing reminder
        if (task.reminderTime > 0L) {

            reminderCalendar.timeInMillis = task.reminderTime
            reminderDateSelected = true
            reminderTimeSelected = true

            updateReminderText(reminderText)

            reminderDateButton.text = SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.getDefault()
            ).format(reminderCalendar.time)

            reminderTimeButton.text = SimpleDateFormat(
                "hh:mm a",
                Locale.getDefault()
            ).format(reminderCalendar.time)

        } else {
            reminderText.text = "No reminder selected"
        }

        // Select reminder date
        reminderDateButton.setOnClickListener {

            DatePickerDialog(
                this,
                { _, year, month, day ->

                    reminderCalendar.set(Calendar.YEAR, year)
                    reminderCalendar.set(Calendar.MONTH, month)
                    reminderCalendar.set(Calendar.DAY_OF_MONTH, day)

                    reminderDateSelected = true

                    reminderDateButton.text =
                        "Date: %02d/%02d/%04d".format(
                            day, month + 1, year
                        )

                    updateReminderText(reminderText)
                },
                reminderCalendar.get(Calendar.YEAR),
                reminderCalendar.get(Calendar.MONTH),
                reminderCalendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Select reminder time
        reminderTimeButton.setOnClickListener {

            TimePickerDialog(
                this,
                { _, hour, minute ->

                    reminderCalendar.set(Calendar.HOUR_OF_DAY, hour)
                    reminderCalendar.set(Calendar.MINUTE, minute)
                    reminderCalendar.set(Calendar.SECOND, 0)
                    reminderCalendar.set(Calendar.MILLISECOND, 0)

                    reminderTimeSelected = true

                    reminderTimeButton.text =
                        "Time: %02d:%02d".format(hour, minute)

                    updateReminderText(reminderText)
                },
                reminderCalendar.get(Calendar.HOUR_OF_DAY),
                reminderCalendar.get(Calendar.MINUTE),
                false
            ).show()
        }

        // Remove reminder
        removeReminderButton.setOnClickListener {

            reminderDateSelected = false
            reminderTimeSelected = false
            reminderCalendar.timeInMillis = 0L

            reminderDateButton.text = "Select Reminder Date"
            reminderTimeButton.text = "Select Reminder Time"
            reminderText.text = "No reminder selected"

            Toast.makeText(
                this,
                "Reminder will be removed when you update the task",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Update task
        saveButton.setOnClickListener {

            val title = titleInput.text.toString().trim()

            if (title.isEmpty()) {
                titleInput.error = "Enter task title"
                return@setOnClickListener
            }

            if (reminderDateSelected != reminderTimeSelected) {
                Toast.makeText(
                    this,
                    "Select both reminder date and time",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val reminderTime = if (
                reminderDateSelected && reminderTimeSelected
            ) {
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

            val updatedTask = Task(
                id = taskId,
                title = title,
                description = descriptionInput.text.toString(),
                category = categoryInput.text.toString(),
                date = dateInput.text.toString(),
                isCompleted = task.isCompleted,
                reminderTime = reminderTime
            )

            repository.updateTask(updatedTask)

            val scheduler = ReminderScheduler(this)
            scheduler.cancelReminder(taskId)

            if (reminderTime > 0L) {
                scheduler.scheduleReminder(
                    taskId,
                    title,
                    reminderTime
                )
            }

            Toast.makeText(
                this,
                "Task Updated Successfully!",
                Toast.LENGTH_SHORT
            ).show()

            finish()
        }
    }

    private fun updateReminderText(textView: TextView) {

        if (reminderDateSelected && reminderTimeSelected) {

            val formatter = SimpleDateFormat(
                "dd/MM/yyyy hh:mm a",
                Locale.getDefault()
            )

            textView.text =
                "Reminder: ${formatter.format(reminderCalendar.time)}"

        } else {
            textView.text = "Please select reminder date and time"
        }
    }
}
