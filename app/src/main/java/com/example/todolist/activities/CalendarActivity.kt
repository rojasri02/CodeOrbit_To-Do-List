
package com.example.todolist.activities

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.CheckBox
import com.example.todolist.R
import com.example.todolist.database.TaskRepository
import com.example.todolist.utils.ThemeHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CalendarActivity : Activity() {

    private lateinit var repository: TaskRepository
    private lateinit var calendarGrid: GridLayout
    private lateinit var monthTitle: TextView
    private lateinit var selectedDateText: TextView
    private lateinit var calendarTasks: LinearLayout
    private lateinit var taskCount: TextView

    private val selectedCalendar = Calendar.getInstance()
    private val displayedCalendar = Calendar.getInstance()

    private val purple = Color.rgb(151, 112, 213)
    private val darkPurple = Color.rgb(48, 35, 78)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        ThemeHelper.applyTheme(this)

        repository = TaskRepository(this)

        calendarGrid = findViewById(R.id.calendarGrid)
        monthTitle = findViewById(R.id.monthTitle)
        selectedDateText = findViewById(R.id.selectedDateText)
        calendarTasks = findViewById(R.id.calendarTasks)
        taskCount = findViewById(R.id.tvCalendarTaskCount)

        findViewById<TextView>(R.id.btnPreviousMonth)
            .setOnClickListener {
                displayedCalendar.add(Calendar.MONTH, -1)
                renderCalendar()
            }

        findViewById<TextView>(R.id.btnNextMonth)
            .setOnClickListener {
                displayedCalendar.add(Calendar.MONTH, 1)
                renderCalendar()
            }

        renderCalendar()
        showTasksForDate()
    }

    override fun onResume() {
        super.onResume()

        if (::calendarTasks.isInitialized) {
            ThemeHelper.applyTheme(this)
            renderCalendar()
            showTasksForDate()
        }
    }

    private fun renderCalendar() {

        val dark = ThemeHelper.isDarkMode(this)

        val textColor = if (dark) Color.WHITE else darkPurple

        monthTitle.setTextColor(textColor)

        monthTitle.text = SimpleDateFormat(
            "MMMM yyyy",
            Locale.getDefault()
        ).format(displayedCalendar.time)

        calendarGrid.removeAllViews()

        val year = displayedCalendar.get(Calendar.YEAR)
        val month = displayedCalendar.get(Calendar.MONTH)

        val firstDay = Calendar.getInstance()
        firstDay.set(year, month, 1)

        val startingDay = firstDay.get(Calendar.DAY_OF_WEEK) - 1

        val daysInMonth = firstDay.getActualMaximum(
            Calendar.DAY_OF_MONTH
        )

        // Empty spaces before first date
        for (i in 0 until startingDay) {
            addEmptyCell()
        }

        // Calendar dates
        for (day in 1..daysInMonth) {

            val dateCell = TextView(this)

            dateCell.text = day.toString()
            dateCell.gravity = Gravity.CENTER
            dateCell.textSize = 13f

            dateCell.setTextColor(textColor)

            val isSelected =
                selectedCalendar.get(Calendar.YEAR) == year &&
                        selectedCalendar.get(Calendar.MONTH) == month &&
                        selectedCalendar.get(Calendar.DAY_OF_MONTH) == day

            if (isSelected) {
                dateCell.setBackgroundColor(
                    if (dark) Color.rgb(118, 80, 184) else purple
                )

                dateCell.setTextColor(Color.WHITE)
                dateCell.setTypeface(null, Typeface.BOLD)

            } else if (dark) {
                dateCell.setBackgroundColor(
                    Color.rgb(57, 39, 83)
                )
            }

            val params = GridLayout.LayoutParams()
            params.width = 0
            params.height = dp(39)

            params.columnSpec = GridLayout.spec(
                GridLayout.UNDEFINED,
                1f
            )

            params.setMargins(dp(2), dp(2), dp(2), dp(2))

            calendarGrid.addView(dateCell, params)

            dateCell.setOnClickListener {

                selectedCalendar.set(year, month, day, 0, 0, 0)
                selectedCalendar.set(Calendar.MILLISECOND, 0)

                displayedCalendar.set(year, month, 1)

                renderCalendar()
                showTasksForDate()
            }
        }
    }

    private fun addEmptyCell() {

        val empty = TextView(this)

        val params = GridLayout.LayoutParams()
        params.width = 0
        params.height = dp(39)

        params.columnSpec = GridLayout.spec(
            GridLayout.UNDEFINED,
            1f
        )

        calendarGrid.addView(empty, params)
    }

    private fun showTasksForDate() {

        val dark = ThemeHelper.isDarkMode(this)

        val textColor = if (dark) Color.WHITE else darkPurple

        val selectedDate = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        ).format(Date(selectedCalendar.timeInMillis))

        selectedDateText.text = "Tasks for $selectedDate"
        selectedDateText.setTextColor(textColor)

        calendarTasks.removeAllViews()

        val tasks = repository.getAllTasks().filter {
            it.date.trim() == selectedDate
        }

        taskCount.text = "${tasks.size} tasks"
        taskCount.setTextColor(textColor)

        if (tasks.isEmpty()) {

            val emptyText = TextView(this)

            emptyText.text = "No tasks for this date! ♡"
            emptyText.textSize = 14f

            emptyText.setTextColor(textColor)

            emptyText.setPadding(
                dp(12),
                dp(15),
                dp(12),
                dp(15)
            )

            calendarTasks.addView(emptyText)
            return
        }

        for (task in tasks) {

            val row = LinearLayout(this)

            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL

            row.setPadding(
                dp(8),
                dp(5),
                dp(8),
                dp(5)
            )

            row.setBackgroundColor(
                if (dark) Color.rgb(57, 39, 83)
                else Color.WHITE
            )

            val checkBox = CheckBox(this)

            checkBox.text = task.title
            checkBox.textSize = 13f
            checkBox.setTextColor(textColor)
            checkBox.isChecked = task.isCompleted

            checkBox.layoutParams = LinearLayout.LayoutParams(
                0,
                dp(45),
                1f
            )

            checkBox.setOnCheckedChangeListener { _, checked ->

                repository.updateTaskStatus(task.id, checked)

                showTasksForDate()
            }

            val star = TextView(this)

            star.text = "☆"
            star.textSize = 23f

            star.setTextColor(
                if (task.isCompleted) purple
                else Color.rgb(240, 176, 65)
            )

            star.gravity = Gravity.CENTER
            star.setPadding(dp(8), 0, dp(8), 0)

            row.addView(checkBox)
            row.addView(star)

            val rowParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(49)
            )

            rowParams.setMargins(0, dp(3), 0, dp(3))

            calendarTasks.addView(row, rowParams)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
