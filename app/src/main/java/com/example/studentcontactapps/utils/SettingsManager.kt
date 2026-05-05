package com.example.studentcontactapps.utils

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = preferences.edit()

    companion object {
        private const val PREF_NAME = "SettingsPrefs"
        private const val DARK_MODE = "darkMode"
        private const val FONT_SIZE = "fontSize"
        private const val NOTIFICATION_ENABLED = "notificationEnabled"
    }

    var isDarkMode: Boolean
        get() = preferences.getBoolean(DARK_MODE, false)
        set(value) {
            editor.putBoolean(DARK_MODE, value)
            editor.apply()
        }

    var fontSize: Int
        get() = preferences.getInt(FONT_SIZE, 14) // default size 14
        set(value) {
            editor.putInt(FONT_SIZE, value)
            editor.apply()
        }

    var isNotificationEnabled: Boolean
        get() = preferences.getBoolean(NOTIFICATION_ENABLED, true)
        set(value) {
            editor.putBoolean(NOTIFICATION_ENABLED, value)
            editor.apply()
        }
}
