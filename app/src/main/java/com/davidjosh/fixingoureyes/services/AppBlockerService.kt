package com.davidjosh.fixingoureyes.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.davidjosh.fixingoureyes.BlockerActivity
import com.davidjosh.fixingoureyes.R
import com.davidjosh.fixingoureyes.database.AppDatabase
import com.davidjosh.fixingoureyes.database.DailyStats
import com.davidjosh.fixingoureyes.database.GroupmentDao
import com.davidjosh.fixingoureyes.database.GroupmentEntity
import kotlinx.coroutines.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

class AppBlockerService : Service() {

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.Main + job)
    
    // Global Pause State
    private var globalPauseEndTime: Long = 0L
    private var countdownJob: Job? = null
    
    private lateinit var database: AppDatabase
    private lateinit var groupmentDao: GroupmentDao
    private var allGroupments: List<GroupmentEntity> = emptyList()
    
    private val NOTIFICATION_ID = 101
    private val CHANNEL_ID = "AppBlockerChannel"

    companion object {
        const val ACTION_LET_ME_IN = "com.davidjosh.fixingoureyes.ACTION_LET_ME_IN"
    }

    override fun onCreate() {
        super.onCreate()
        
        database = AppDatabase.getDatabase(this)
        groupmentDao = database.groupmentDao()
        
        scope.launch {
            groupmentDao.getAllGroupments().collect {
                allGroupments = it
            }
        }
        
        createNotificationChannel()
        startForegroundService()
        startMonitoring()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_LET_ME_IN) {
            startGlobalPause()
        }
        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "App Blocker Monitoring"
            val descriptionText = "Shows when the app is monitoring and blocking apps"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun startForegroundService() {
        val notification = createNotification("Fixing Our Eyes is monitoring")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotification(contentText: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Fixing Our Eyes")
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(text: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, createNotification(text))
    }

    private fun startMonitoring() {
        scope.launch {
            while (isActive) {
                val currentTime = System.currentTimeMillis()
                
                if (currentTime >= globalPauseEndTime) {
                    val foregroundApp = getForegroundApp()
                    
                    if (foregroundApp != null && foregroundApp != packageName) {
                        val activeGroupment = allGroupments.find { groupment ->
                            val isAppSelected = groupment.selectedApps.split(",").contains(foregroundApp)
                            val isActiveTime = isTimeActive(groupment.startTime, groupment.endTime)
                            isAppSelected && isActiveTime
                        }

                        if (activeGroupment != null) {
                            launchBlocker(activeGroupment.theme)
                        }
                    }
                }
                delay(1000)
            }
        }
    }

    private fun launchBlocker(theme: String) {
        scope.launch {
            val today = LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
            groupmentDao.insertInitialStats(DailyStats(today))
            groupmentDao.incrementBlockedAttempts(today)
        }

        val intent = Intent(this, BlockerActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            putExtra("theme", theme)
        }
        startActivity(intent)
    }

    private fun isTimeActive(startTime: String, endTime: String): Boolean {
        return try {
            val formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)
            val start = LocalTime.parse(startTime, formatter)
            val end = LocalTime.parse(endTime, formatter)
            val now = LocalTime.now()

            if (start.isBefore(end)) {
                now.isAfter(start) && now.isBefore(end)
            } else {
                now.isAfter(start) || now.isBefore(end)
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun getForegroundApp(): String? {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val time = System.currentTimeMillis()
        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            time - 1000 * 60,
            time
        )
        return stats?.maxByOrNull { it.lastTimeUsed }?.packageName
    }

    private fun startGlobalPause() {
        globalPauseEndTime = System.currentTimeMillis() + (3 * 60 * 1000) // 3 mins
        
        countdownJob?.cancel()
        countdownJob = scope.launch {
            while (System.currentTimeMillis() < globalPauseEndTime) {
                val remainingMillis = globalPauseEndTime - System.currentTimeMillis()
                val remainingSecondsTotal = remainingMillis / 1000
                val minutes = remainingSecondsTotal / 60
                val seconds = remainingSecondsTotal % 60
                
                val timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
                updateNotification("Pause active: $timeString remaining")
                
                delay(1000)
            }
            updateNotification("Fixing Our Eyes is monitoring")
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }
}
