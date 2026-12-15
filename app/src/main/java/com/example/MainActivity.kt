package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.notifications.NotificationHelper
import com.example.ui.DefineHealthApp
import com.example.ui.theme.DefineHealthTheme

class MainActivity : ComponentActivity() {
    private var launchDestination by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.ensureChannels(this)
        launchDestination = intent?.getStringExtra(NotificationHelper.EXTRA_NAV_DESTINATION)

        enableEdgeToEdge()
        setContent {
            DefineHealthTheme {
                DefineHealthApp(initialDestination = launchDestination)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchDestination = intent.getStringExtra(NotificationHelper.EXTRA_NAV_DESTINATION)
    }
}
