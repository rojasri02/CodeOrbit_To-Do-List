
package com.example.todolist.activities

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.*
import android.content.Intent
import com.example.todolist.R
import com.example.todolist.utils.ThemeHelper

class SettingsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val preferences = getSharedPreferences(
            "PandaSettings",
            MODE_PRIVATE
        )

        val darkMode = findViewById<Switch>(R.id.switchDarkMode)
        val notifications = findViewById<Switch>(R.id.switchNotifications)

        // Load saved settings
        darkMode.isChecked =
            preferences.getBoolean("darkMode", false)

        notifications.isChecked =
            preferences.getBoolean("notifications", true)

        // Apply current theme
        ThemeHelper.applyTheme(this)

        // Dark / Light Mode
        darkMode.setOnCheckedChangeListener { _, checked ->

            preferences.edit()
                .putBoolean("darkMode", checked)
                .apply()

            recreate()
        }

        // Notifications
        notifications.setOnCheckedChangeListener { _, checked ->

            preferences.edit()
                .putBoolean("notifications", checked)
                .apply()

            Toast.makeText(
                this,
                if (checked) "Notifications enabled"
                else "Notifications disabled",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Back button
        findViewById<TextView>(R.id.btnSettingsBack)
            .setOnClickListener {
                finish()
            }

        // Language
        findViewById<LinearLayout>(R.id.btnLanguage)
            .setOnClickListener {

                val languages = arrayOf("English", "Tamil")

                AlertDialog.Builder(this)
                    .setTitle("Choose Language")
                    .setItems(languages) { _, position ->

                        Toast.makeText(
                            this,
                            "${languages[position]} selected",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .show()
            }

        // About
        findViewById<LinearLayout>(R.id.btnAbout)
            .setOnClickListener {

                AlertDialog.Builder(this)
                    .setTitle("About PandaTasks")
                    .setMessage(
                        "PandaTasks helps you plan, organize and complete your daily tasks."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }

        // Help
        findViewById<LinearLayout>(R.id.btnHelp)
            .setOnClickListener {

                AlertDialog.Builder(this)
                    .setTitle("Help & Support")
                    .setMessage(
                        "Use PandaTasks to add, edit, organize and complete your daily tasks."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }

        // Privacy
        findViewById<LinearLayout>(R.id.btnPrivacy)
            .setOnClickListener {

                AlertDialog.Builder(this)
                    .setTitle("Privacy Policy")
                    .setMessage(
                        "Your tasks are stored locally on this device."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }

        // Logout
        findViewById<Button>(R.id.btnLogout)
            .setOnClickListener {

                AlertDialog.Builder(this)
                    .setTitle("Log Out")
                    .setMessage(
                        "Are you sure you want to exit PandaTasks?"
                    )
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Yes") { _, _ ->

                        val intent = Intent(
                            this,
                            WelcomeActivity::class.java
                        )

                        intent.flags =
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                    Intent.FLAG_ACTIVITY_NEW_TASK

                        startActivity(intent)
                        finish()
                    }
                    .show()
            }
    }
}
