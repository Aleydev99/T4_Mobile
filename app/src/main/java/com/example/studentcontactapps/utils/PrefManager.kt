package com.example.studentcontactapps.utils

import android.content.Context
import android.content.SharedPreferences

class PrefManager(context: Context) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = preferences.edit()

    companion object {
        private const val PREF_NAME = "StudentContactPrefs"
        private const val IS_LOGGED_IN = "isLoggedIn"
        private const val USERNAME = "username"
        private const val REMEMBER_ME = "rememberMe"
    }

    var isLoggedIn: Boolean
        get() = preferences.getBoolean(IS_LOGGED_IN, false)
        set(value) {
            editor.putBoolean(IS_LOGGED_IN, value)
            editor.apply()
        }

    var username: String?
        get() = preferences.getString(USERNAME, "")
        set(value) {
            editor.putString(USERNAME, value)
            editor.apply()
        }

    var rememberMe: Boolean
        get() = preferences.getBoolean(REMEMBER_ME, false)
        set(value) {
            editor.putBoolean(REMEMBER_ME, value)
            editor.apply()
        }

    fun logout() {
        editor.clear()
        editor.apply()
    }
}
