package com.davidjosh.fixingoureyes

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidjosh.fixingoureyes.screens.MainDashboard
import com.davidjosh.fixingoureyes.screens.CreateGroupmentScreen
import com.davidjosh.fixingoureyes.screens.PermissionsScreen
import com.davidjosh.fixingoureyes.screens.SplashScreen
import com.davidjosh.fixingoureyes.screens.SettingsScreen
import com.davidjosh.fixingoureyes.screens.AnalyticsScreen
import com.davidjosh.fixingoureyes.components.LockOverlayScreen

@Composable
fun AppNavigation(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    var hasAllPermissions by remember {
        mutableStateOf(
            PermissionsHelper.hasUsageStatsPermission(context) &&
                    PermissionsHelper.hasOverlayPermission(context) &&
                    PermissionsHelper.hasNotificationPermission(context)
        )
    }

    if (viewModel.showSplash) {
        SplashScreen(onTimeout = { viewModel.onSplashFinished() })
    } else if (viewModel.isAppLocked) {
        LockOverlayScreen(
            onCloseClick = { viewModel.setLocked(false) },
            onLetMeInClick = { viewModel.setLocked(false) }
        )
    } else if (!hasAllPermissions) {
        PermissionsScreen(
            onCheckAgainClick = {
                val updatedStatus = PermissionsHelper.hasUsageStatsPermission(context) &&
                        PermissionsHelper.hasOverlayPermission(context) &&
                        PermissionsHelper.hasNotificationPermission(context)
                hasAllPermissions = updatedStatus
                if (updatedStatus) {
                    context.startService(Intent(context, com.davidjosh.fixingoureyes.services.AppBlockerService::class.java))
                    viewModel.navigateTo("dashboard")
                }
            }
        )
    } else {
        val showBottomBar = viewModel.currentScreen in listOf("dashboard", "analytics", "settings")

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 8.dp
                    ) {
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                            label = { Text("Home") },
                            selected = viewModel.currentScreen == "dashboard",
                            onClick = { viewModel.navigateTo("dashboard") }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Info, contentDescription = "Analytics") },
                            label = { Text("Trends") },
                            selected = viewModel.currentScreen == "analytics",
                            onClick = { viewModel.navigateTo("analytics") }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                            label = { Text("Settings") },
                            selected = viewModel.currentScreen == "settings",
                            onClick = { viewModel.navigateTo("settings") }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (viewModel.currentScreen) {
                    "dashboard" -> MainDashboard(
                        viewModel = viewModel,
                        onNavigate = { viewModel.navigateTo("create_groupment") },
                        onTestLockClick = { viewModel.setLocked(true) },
                        onSettingsClick = { viewModel.navigateTo("settings") }
                    )
                    "analytics" -> AnalyticsScreen(
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo("dashboard") }
                    )
                    "create_groupment" -> CreateGroupmentScreen(
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo("dashboard") }
                    )
                    "settings" -> SettingsScreen(
                        onBack = { viewModel.navigateTo("dashboard") }
                    )
                }
            }
        }
    }
}
