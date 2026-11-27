package com.example.todolist.utils

import android.app.Activity
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Button
import android.widget.ScrollView

object ThemeHelper {

    private const val PREFS = "PandaSettings"
    private const val KEY_DARK = "darkMode"

    fun isDarkMode(activity: Activity): Boolean {
        return activity.getSharedPreferences(
            PREFS,
            Activity.MODE_PRIVATE
        ).getBoolean(KEY_DARK, false)
    }

    fun applyTheme(activity: Activity) {

        val dark = isDarkMode(activity)

        val background = if (dark) {
            Color.rgb(36, 22, 61)
        } else {
            Color.rgb(245, 233, 255)
        }

        val textColor = if (dark) {
            Color.WHITE
        } else {
            Color.rgb(48, 35, 78)
        }

        val buttonColor = if (dark) {
            Color.rgb(118, 80, 184)
        } else {
            Color.rgb(201, 139, 232)
        }

        val root = activity.findViewById<View>(
            android.R.id.content
        )

        root.setBackgroundColor(background)

        updateViews(
            root,
            background,
            textColor,
            buttonColor
        )
    }

    private fun updateViews(
        view: View,
        background: Int,
        textColor: Int,
        buttonColor: Int
    ) {

        if (view is ScrollView) {
            view.setBackgroundColor(background)
        }

        if (view is TextView) {
            view.setTextColor(textColor)
        }

        if (view is Button) {
            view.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    buttonColor
                )
        }

        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                updateViews(
                    view.getChildAt(i),
                    background,
                    textColor,
                    buttonColor
                )
            }
        }
    }
}
