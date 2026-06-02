package com.davidjosh.fixingoureyes.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidjosh.fixingoureyes.PermissionsHelper

@Composable
fun PermissionsScreen(onCheckAgainClick: () -> Unit) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    
    var hasNotificationPermission by remember { 
        mutableStateOf(PermissionsHelper.hasNotificationPermission(context)) 
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Permissions Required",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "To help you stay focused, Fixing Our Eyes needs special permissions to block distracting apps and show reminders.",
            textAlign = TextAlign.Center,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Notification Permission Section
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Text(
                text = "Notifications",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            Text(
                text = "Needed to show the monitoring status and countdown timer.",
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp),
                textAlign = TextAlign.Start
            )
            Button(
                onClick = {
                    notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !hasNotificationPermission
            ) {
                Text(if (hasNotificationPermission) "Notification Permission Granted" else "Grant Notification Permission")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Usage Access Section
        Text(
            text = "Usage Access",
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        Text(
            text = "Needed to detect when distracting apps are opened.",
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp),
            textAlign = TextAlign.Start
        )
        Button(
            onClick = {
                val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Grant Usage Access")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Overlay Permission Section
        Text(
            text = "Display Over Other Apps",
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        Text(
            text = "Needed to show the scripture lock screen.",
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp),
            textAlign = TextAlign.Start
        )
        Button(
            onClick = {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Grant Display Over Other Apps")
        }

        Spacer(modifier = Modifier.height(32.dp))

        TextButton(onClick = onCheckAgainClick) {
            Text("I've granted them, continue")
        }
    }
}
