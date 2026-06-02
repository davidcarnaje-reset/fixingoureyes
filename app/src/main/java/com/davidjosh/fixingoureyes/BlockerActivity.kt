package com.davidjosh.fixingoureyes

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.davidjosh.fixingoureyes.components.LockOverlayScreen
import com.davidjosh.fixingoureyes.database.AppDatabase
import com.davidjosh.fixingoureyes.database.DailyStats
import com.davidjosh.fixingoureyes.services.AppBlockerService
import com.davidjosh.fixingoureyes.ui.theme.FixingOurEyesTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneOffset

class BlockerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val verseTheme = intent.getStringExtra("theme") ?: "Default"
        
        setContent {
            FixingOurEyesTheme {
                LockOverlayScreen(
                    verseTheme = verseTheme,
                    onCloseClick = {
                        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        startActivity(homeIntent)
                        finish()
                    },
                    onLetMeInClick = {
                        val database = AppDatabase.getDatabase(this@BlockerActivity)
                        val groupmentDao = database.groupmentDao()
                        CoroutineScope(Dispatchers.IO).launch {
                            val today = LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
                            groupmentDao.insertInitialStats(DailyStats(today))
                            groupmentDao.incrementLetMeInCount(today)
                        }

                        val serviceIntent = Intent(this, AppBlockerService::class.java).apply {
                            action = AppBlockerService.ACTION_LET_ME_IN
                        }
                        startService(serviceIntent)
                        finish()
                    }
                )
            }
        }
    }

    override fun onBackPressed() {
        // Prevent going back to the blocked app
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
        super.onBackPressed()
    }
}
