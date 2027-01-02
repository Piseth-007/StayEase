package com.example.stayease

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.stayease.data.StayEaseRepositoryProvider
import com.example.stayease.notifications.StayEaseFirebaseMessagingService
import com.example.stayease.notifications.StayEaseNotificationHelper
import com.example.stayease.preferences.StayEaseAppPreferences
import com.example.stayease.ui.screens.StayEaseSplashScreen
import com.example.stayease.ui.theme.StayEaseTheme

class MainActivity : ComponentActivity() {
    private var pendingNotificationDestination by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashScreenView ->
                splashScreenView.remove()
            }
        }

        StayEaseAppPreferences.initialize(applicationContext)
        StayEaseRepositoryProvider.initialize(applicationContext)
        StayEaseNotificationHelper.ensureChannels(applicationContext)
        StayEaseFirebaseMessagingService.fetchAndLogRegistrationToken()

        val initialDestination = extractNotificationDestination(intent)
        if (initialDestination != null) {
            pendingNotificationDestination = initialDestination
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            StayEaseTheme(darkTheme = false) {
                var showSplash by rememberSaveable { mutableStateOf(initialDestination == null) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    Crossfade(
                        targetState = showSplash,
                        animationSpec = tween(durationMillis = 360),
                        label = "splashCrossfade",
                    ) { isSplashing ->
                        if (isSplashing) {
                            StayEaseSplashScreen(
                                onFinished = { showSplash = false },
                            )
                        } else {
                            StayEaseNavigation(
                                pendingNotificationDestination = pendingNotificationDestination,
                                onNotificationDestinationHandled = {
                                    pendingNotificationDestination = null
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractNotificationDestination(intent)?.let { destination ->
            pendingNotificationDestination = destination
        }
    }

    private fun extractNotificationDestination(intent: Intent?): String? {
        return intent?.getStringExtra(StayEaseNotificationHelper.EXTRA_NAVIGATE_TO)
            ?.takeIf { it.isNotBlank() }
    }
}
