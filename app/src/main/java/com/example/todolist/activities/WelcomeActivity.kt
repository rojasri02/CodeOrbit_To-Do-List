package com.example.todolist.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import com.example.todolist.R

class WelcomeActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        val btnContinue = findViewById<Button>(R.id.btnContinue)
        val pandaImage = findViewById<ImageView>(R.id.imgWelcomePanda)

        btnContinue.setOnClickListener {
            openHomeScreen()
        }

        pandaImage.setOnClickListener {
            openHomeScreen()
        }
    }

    private fun openHomeScreen() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
