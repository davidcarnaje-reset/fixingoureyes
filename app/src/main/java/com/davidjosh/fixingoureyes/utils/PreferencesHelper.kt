package com.davidjosh.fixingoureyes.utils

import android.content.Context
import android.content.SharedPreferences

class PreferencesHelper(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("fixing_our_eyes_prefs", Context.MODE_PRIVATE)

    var isAutoBootEnabled: Boolean
        get() = prefs.getBoolean("auto_boot_enabled", true)
        set(value) = prefs.edit().putBoolean("auto_boot_enabled", value).apply()
}
