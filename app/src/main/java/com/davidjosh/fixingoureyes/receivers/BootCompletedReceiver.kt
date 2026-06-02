package com.davidjosh.fixingoureyes.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.davidjosh.fixingoureyes.services.AppBlockerService
import com.davidjosh.fixingoureyes.utils.PreferencesHelper

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefsHelper = PreferencesHelper(context)
            if (prefsHelper.isAutoBootEnabled) {
                val serviceIntent = Intent(context, AppBlockerService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            }
        }
    }
}
