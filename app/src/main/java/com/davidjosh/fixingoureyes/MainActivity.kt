package com.davidjosh.fixingoureyes

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.davidjosh.fixingoureyes.services.AppBlockerService
import com.davidjosh.fixingoureyes.ui.theme.FixingOurEyesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FixingOurEyesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val context = LocalContext.current
                    LaunchedEffect(Unit) {
                        if (PermissionsHelper.hasUsageStatsPermission(context) && 
                            PermissionsHelper.hasOverlayPermission(context)) {
                            context.startService(Intent(context, AppBlockerService::class.java))
                        }
                    }
                    AppNavigation()
                }
            }
        }
    }
}

