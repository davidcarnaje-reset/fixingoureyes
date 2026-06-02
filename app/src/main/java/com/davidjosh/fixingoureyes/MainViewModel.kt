package com.davidjosh.fixingoureyes

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.davidjosh.fixingoureyes.database.AppDatabase
import com.davidjosh.fixingoureyes.database.DailyStats
import com.davidjosh.fixingoureyes.database.GroupmentEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneOffset

data class AppInfo(
    val name: String,
    val packageName: String
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val groupmentDao = database.groupmentDao()

    var showSplash by mutableStateOf(true)
        private set
        
    var currentScreen by mutableStateOf("dashboard")
        private set
        
    var isAppLocked by mutableStateOf(false)
        private set

    var installedApps by mutableStateOf<List<AppInfo>>(emptyList())
        private set

    val allGroupments: StateFlow<List<GroupmentEntity>> = groupmentDao.getAllGroupments()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val todayStats: StateFlow<DailyStats> = groupmentDao.getStatsForDate(
        LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
    ).map { it ?: DailyStats(LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailyStats(LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli())
        )

    val weeklyStats: StateFlow<List<DailyStats>> = groupmentDao.getWeeklyStats()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        fetchInstalledApps()
    }

    fun onSplashFinished() {
        showSplash = false
    }

    fun navigateTo(screen: String) {
        currentScreen = screen
    }

    fun setLocked(locked: Boolean) {
        isAppLocked = locked
    }

    private fun fetchInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = getApplication<Application>().packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN, null)
            mainIntent.addCategory(Intent.CATEGORY_LAUNCHER)
            
            val resolvedInfos = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                pm.queryIntentActivities(mainIntent, 0)
            }

            val apps = resolvedInfos.map { info ->
                AppInfo(
                    name = info.loadLabel(pm).toString(),
                    packageName = info.activityInfo.packageName
                )
            }.sortedBy { it.name }
            
            installedApps = apps
        }
    }

    fun saveGroupment(name: String, start: String, end: String, apps: String, theme: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val newGroupment = GroupmentEntity(
                groupName = name,
                startTime = start,
                endTime = end,
                selectedApps = apps,
                theme = theme
            )
            groupmentDao.insertGroupment(newGroupment)
        }
    }

    fun deleteGroupment(groupment: GroupmentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            groupmentDao.deleteGroupment(groupment)
        }
    }
}
