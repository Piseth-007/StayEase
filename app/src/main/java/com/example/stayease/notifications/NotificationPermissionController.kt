package com.example.stayease.notifications

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.stayease.preferences.LocalAppStrings
import com.example.stayease.ui.theme.AppSurface
import com.example.stayease.ui.theme.BorderLight
import com.example.stayease.ui.theme.ForestGreen
import com.example.stayease.ui.theme.StayEaseSpacing
import com.example.stayease.ui.theme.TextPrimary
import com.example.stayease.ui.theme.TextSecondary
import com.example.stayease.ui.theme.WarmOrangeDeep
import com.example.stayease.ui.theme.WarmOrangeSoft

@Stable
class NotificationPermissionController(
    val isPermissionGranted: Boolean,
    val requestEnableFromUser: () -> Unit,
    val requestInitialPromptIfNeeded: () -> Unit,
)

/**
 * Safe 3-state runtime permission controller for POST_NOTIFICATIONS (Android 13+).
 * - Always queries actual OS permission state dynamically on composition and ON_RESUME.
 * - Shows a rationale dialog when shouldShowRequestPermissionRationale() is true.
 * - Redirects to Android App Notification Settings if permanently denied when the user taps "Turn on".
 * - Keeps the app fully usable if the user taps "Don't allow".
 */
@Composable
fun rememberNotificationPermissionController(
    onPermissionResult: (Boolean) -> Unit = {},
): NotificationPermissionController {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }

    var permissionVersion by remember { mutableIntStateOf(0) }
    var showRationaleDialog by remember { mutableStateOf(false) }
    var pendingUserInitiatedRequest by remember { mutableStateOf(false) }

    // Re-evaluate OS permission dynamically whenever returning from Android Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionVersion += 1
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Dynamic check tied to permissionVersion so it is never stale
    val isGranted = remember(permissionVersion, context) {
        StayEaseNotificationHelper.hasNotificationPermission(context)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val wasUserInitiated = pendingUserInitiatedRequest
        pendingUserInitiatedRequest = false
        permissionVersion += 1
        onPermissionResult(granted)

        if (!granted && wasUserInitiated && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val canStillAsk = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(
                    it,
                    Manifest.permission.POST_NOTIFICATIONS,
                )
            } ?: false
            if (!canStillAsk) {
                // Permanently denied ("Don't ask again") -> direct user to Notification Settings
                StayEaseNotificationHelper.openNotificationSettings(context)
            }
        }
    }

    if (showRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showRationaleDialog = false },
            containerColor = AppSurface,
            shape = RoundedCornerShape(20.dp),
            icon = {
                Icon(
                    imageVector = Icons.Outlined.NotificationsOff,
                    contentDescription = "Enable notifications",
                    tint = ForestGreen,
                    modifier = Modifier.size(28.dp),
                )
            },
            title = {
                Text(
                    text = "Turn on notifications?",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            },
            text = {
                Text(
                    text = "Allow StayEase to notify you when a booking is confirmed or updated, and when new seasonal room offers arrive.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRationaleDialog = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            pendingUserInitiatedRequest = true
                            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            StayEaseNotificationHelper.openNotificationSettings(context)
                        }
                    },
                    shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = Color.White,
                    ),
                ) {
                    Text("Continue", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRationaleDialog = false }) {
                    Text("Not now", color = TextSecondary)
                }
            },
        )
    }

    val requestEnableFromUser: () -> Unit = {
        val currentlyGranted = StayEaseNotificationHelper.hasNotificationPermission(context)
        if (currentlyGranted) {
            permissionVersion += 1
            onPermissionResult(true)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val shouldShowRationale = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(
                    it,
                    Manifest.permission.POST_NOTIFICATIONS,
                )
            } ?: false

            when {
                shouldShowRationale -> {
                    showRationaleDialog = true
                }
                !StayEaseNotificationHelper.hasAlreadyAutoPrompted(context) -> {
                    StayEaseNotificationHelper.markAutoPrompted(context)
                    pendingUserInitiatedRequest = true
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    // System permission was previously denied permanently or switched off in OS Settings
                    StayEaseNotificationHelper.openNotificationSettings(context)
                }
            }
        } else {
            // Android 12 and below: notifications toggled off in OS settings
            StayEaseNotificationHelper.openNotificationSettings(context)
        }
    }

    val requestInitialPromptIfNeeded: () -> Unit = {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !StayEaseNotificationHelper.hasNotificationPermission(context) &&
            !StayEaseNotificationHelper.hasAlreadyAutoPrompted(context)
        ) {
            StayEaseNotificationHelper.markAutoPrompted(context)
            pendingUserInitiatedRequest = false
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    return NotificationPermissionController(
        isPermissionGranted = isGranted,
        requestEnableFromUser = requestEnableFromUser,
        requestInitialPromptIfNeeded = requestInitialPromptIfNeeded,
    )
}

@Composable
fun NotificationsOffBanner(
    onTurnOnClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
) {
    val strings = LocalAppStrings.current
    val resolvedTitle = title ?: strings.notificationsOffTitle
    val resolvedMessage = message ?: strings.notificationsOffHomeMessage

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
        color = WarmOrangeSoft,
        border = BorderStroke(1.dp, BorderLight),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AppSurface,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsOff,
                    contentDescription = resolvedTitle,
                    tint = WarmOrangeDeep,
                    modifier = Modifier.padding(8.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = resolvedTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )
                Text(
                    text = resolvedMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }

            Button(
                onClick = onTurnOnClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = strings.turnOn,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
