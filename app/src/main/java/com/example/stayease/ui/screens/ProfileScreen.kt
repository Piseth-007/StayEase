package com.example.stayease.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.User
import com.example.stayease.model.UserRole
import com.example.stayease.notifications.NotificationsOffBanner
import com.example.stayease.preferences.LocalAppStrings
import com.example.stayease.preferences.StayEaseAppPreferences
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.StayEaseScreenHeader
import com.example.stayease.ui.theme.AppBackground
import com.example.stayease.ui.theme.AppSurface
import com.example.stayease.ui.theme.AppSurfaceSubtle
import com.example.stayease.ui.theme.BorderLight
import com.example.stayease.ui.theme.DividerLight
import com.example.stayease.ui.theme.ForestGreen
import com.example.stayease.ui.theme.OnSoftSage
import com.example.stayease.ui.theme.SoftSage
import com.example.stayease.ui.theme.SoftSageLight
import com.example.stayease.ui.theme.StatusRejectedText
import com.example.stayease.ui.theme.StayEaseSpacing
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.TextPrimary
import com.example.stayease.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Suppress("UNUSED_PARAMETER")
@Composable
fun ProfileScreen(
    viewModel: StayEaseViewModel,
    onBackClick: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onMyTripsClick: () -> Unit = {},
    onSavedStaysClick: () -> Unit = {},
    onExploreClick: () -> Unit = onBackClick,
    modifier: Modifier = Modifier,
    isNotificationPermissionGranted: Boolean = true,
    onRequestNotificationPermission: () -> Unit = {},
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val savedListingIds by viewModel.savedListingIds.collectAsStateWithLifecycle()
    val preferredCurrency by viewModel.preferredCurrency.collectAsStateWithLifecycle()
    val preferredLanguage by viewModel.preferredLanguage.collectAsStateWithLifecycle()
    val bookingNotificationsEnabled by viewModel.bookingNotificationsEnabled.collectAsStateWithLifecycle()
    val dealAlertsEnabled by viewModel.dealAlertsEnabled.collectAsStateWithLifecycle()

    val confirmedBookings = bookings.filter { it.status == BookingStatus.CONFIRMED }
    val totalNightsBooked = confirmedBookings.sumOf { it.totalNights }

    ProfileScreenContent(
        currentUser = currentUser,
        activeTripsCount = confirmedBookings.size,
        savedStaysCount = savedListingIds.size,
        totalNightsBooked = totalNightsBooked,
        preferredCurrency = preferredCurrency,
        preferredLanguage = preferredLanguage,
        bookingNotificationsEnabled = bookingNotificationsEnabled,
        dealAlertsEnabled = dealAlertsEnabled,
        onPreferredCurrencyChanged = viewModel::onPreferredCurrencyChanged,
        onPreferredLanguageChanged = viewModel::onPreferredLanguageChanged,
        onBookingNotificationsToggled = viewModel::onBookingNotificationsToggled,
        onDealAlertsToggled = viewModel::onDealAlertsToggled,
        onUpdateUserProfile = viewModel::updateUserProfile,
        onOpenAdminPanel = onOpenAdminPanel,
        onSignInClick = onSignInClick,
        onSignOutClick = onSignOutClick,
        onMyTripsClick = onMyTripsClick,
        onSavedStaysClick = onSavedStaysClick,
        isNotificationPermissionGranted = isNotificationPermissionGranted,
        onRequestNotificationPermission = onRequestNotificationPermission,
        modifier = modifier,
    )
}

@Composable
private fun ProfileScreenContent(
    currentUser: User?,
    activeTripsCount: Int,
    savedStaysCount: Int,
    totalNightsBooked: Int,
    preferredCurrency: String,
    preferredLanguage: String,
    bookingNotificationsEnabled: Boolean,
    dealAlertsEnabled: Boolean,
    onPreferredCurrencyChanged: (String) -> Unit,
    onPreferredLanguageChanged: (String) -> Unit,
    onBookingNotificationsToggled: (Boolean) -> Unit,
    onDealAlertsToggled: (Boolean) -> Unit,
    onUpdateUserProfile: (
        name: String,
        phone: String,
        city: String,
        bio: String,
        onResult: (Result<User>) -> Unit,
    ) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onMyTripsClick: () -> Unit = {},
    onSavedStaysClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    isNotificationPermissionGranted: Boolean = true,
    onRequestNotificationPermission: () -> Unit = {},
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showEditProfileDialog by rememberSaveable { mutableStateOf(false) }
    var isSavingProfile by remember { mutableStateOf(false) }
    var showCurrencyDialog by rememberSaveable { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var showHelpDialog by rememberSaveable { mutableStateOf(false) }
    var showPolicyDialog by rememberSaveable { mutableStateOf(false) }
    var showSignOutConfirmDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        topBar = {
            StayEaseScreenHeader(
                title = strings.profileTitle,
                trailingAction = if (currentUser != null) {
                    {
                        TextButton(onClick = { showEditProfileDialog = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = strings.edit,
                                tint = ForestGreen,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.edit,
                                style = MaterialTheme.typography.labelLarge,
                                color = ForestGreen,
                            )
                        }
                    }
                } else {
                    null
                },
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 84.dp),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = StayEaseSpacing.screenHorizontal,
                end = StayEaseSpacing.screenHorizontal,
                top = 16.dp,
                bottom = 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // 1. Clean Identity & Activity Card
            item {
                ProfileIdentityCard(
                    user = currentUser,
                    activeTripsCount = activeTripsCount,
                    savedStaysCount = savedStaysCount,
                    totalNights = totalNightsBooked,
                    onTripsClick = onMyTripsClick,
                    onSavedClick = onSavedStaysClick,
                    onSignInClick = onSignInClick,
                )
            }

            // 2. Account Section (Signed-In Only)
            if (currentUser != null) {
                item {
                    SettingsSection(label = strings.accountSection) {
                        SettingsNavRow(
                            icon = Icons.Outlined.PersonOutline,
                            title = strings.personalInformation,
                            subtitle = currentUser.city.ifBlank { "Phnom Penh, Cambodia" },
                            onClick = { showEditProfileDialog = true },
                        )

                        if (currentUser.role == UserRole.ADMIN) {
                            HorizontalDivider(
                                color = DividerLight,
                                modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                            )
                            SettingsNavRow(
                                icon = Icons.Outlined.AdminPanelSettings,
                                title = strings.adminPanel,
                                subtitle = strings.adminPanelSubtitle,
                                onClick = onOpenAdminPanel,
                            )
                        }
                    }
                }
            }

            // 3. Account Settings & Notifications
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!isNotificationPermissionGranted) {
                        NotificationsOffBanner(
                            onTurnOnClick = onRequestNotificationPermission,
                            title = strings.notificationsOffTitle,
                            message = strings.notificationsOffProfileMessage,
                        )
                    }
                    SettingsSection(label = strings.settingsAndNotifications) {
                        SettingsNavRow(
                            icon = Icons.Outlined.AttachMoney,
                            title = strings.currencyLabel,
                            trailingValue = preferredCurrency,
                            onClick = { showCurrencyDialog = true },
                        )
                        HorizontalDivider(
                            color = DividerLight,
                            modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                        )
                        SettingsNavRow(
                            icon = Icons.Outlined.Language,
                            title = strings.languageLabel,
                            trailingValue = preferredLanguage,
                            onClick = { showLanguageDialog = true },
                        )
                        HorizontalDivider(
                            color = DividerLight,
                            modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                        )
                        SettingsSwitchRow(
                            icon = Icons.Outlined.Notifications,
                            title = strings.bookingNotificationsLabel,
                            subtitle = if (!isNotificationPermissionGranted) strings.offInSystemSettings else null,
                            checked = bookingNotificationsEnabled && isNotificationPermissionGranted,
                            onCheckedChange = { enabled ->
                                if (enabled && !isNotificationPermissionGranted) {
                                    onBookingNotificationsToggled(true)
                                    onRequestNotificationPermission()
                                } else {
                                    onBookingNotificationsToggled(enabled)
                                }
                            },
                        )
                        HorizontalDivider(
                            color = DividerLight,
                            modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                        )
                        SettingsSwitchRow(
                            icon = Icons.Outlined.LocalOffer,
                            title = strings.offersAndNewRoomsLabel,
                            subtitle = if (!isNotificationPermissionGranted) strings.offInSystemSettings else null,
                            checked = dealAlertsEnabled && isNotificationPermissionGranted,
                            onCheckedChange = { enabled ->
                                if (enabled && !isNotificationPermissionGranted) {
                                    onDealAlertsToggled(true)
                                    onRequestNotificationPermission()
                                } else {
                                    onDealAlertsToggled(enabled)
                                }
                            },
                        )
                    }
                }
            }

            // 4. Help & Support
            item {
                SettingsSection(label = strings.helpAndSupportSection) {
                    SettingsNavRow(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = strings.helpCenterAndSupport,
                        onClick = { showHelpDialog = true },
                    )
                    HorizontalDivider(
                        color = DividerLight,
                        modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                    )
                    SettingsNavRow(
                        icon = Icons.Outlined.Policy,
                        title = strings.cancellationAndPrivacy,
                        onClick = { showPolicyDialog = true },
                    )
                }
            }

            // 5. Logout & Quiet Version Footer
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (currentUser != null) {
                        OutlinedButton(
                            onClick = { showSignOutConfirmDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(StayEaseSpacing.buttonHeight),
                            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                            border = BorderStroke(1.dp, BorderLight),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = AppSurface,
                                contentColor = StatusRejectedText,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.logOut,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    Text(
                        text = "StayEase · Version 1.0.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }

    // Dialogs
    if (showEditProfileDialog && currentUser != null) {
        EditProfileDialog(
            user = currentUser,
            isSaving = isSavingProfile,
            onDismiss = { if (!isSavingProfile) showEditProfileDialog = false },
            onSave = { name, phone, city, bio ->
                isSavingProfile = true
                onUpdateUserProfile(name, phone, city, bio) { result ->
                    isSavingProfile = false
                    result.onSuccess {
                        showEditProfileDialog = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(strings.profileUpdatedMessage)
                        }
                    }.onFailure { err ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(err.message ?: "Could not update profile")
                        }
                    }
                }
            },
        )
    }

    if (showCurrencyDialog) {
        SingleChoicePreferenceDialog(
            title = strings.currencyLabel,
            subtitle = strings.currencyRateNote,
            options = listOf(
                StayEaseAppPreferences.CURRENCY_USD,
                StayEaseAppPreferences.CURRENCY_KHR,
            ),
            selectedOption = preferredCurrency,
            closeLabel = strings.close,
            onDismiss = { showCurrencyDialog = false },
            onSelect = { chosen ->
                onPreferredCurrencyChanged(chosen)
                showCurrencyDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("${strings.currencyUpdatedPrefix} $chosen")
                }
            },
        )
    }

    if (showLanguageDialog) {
        SingleChoicePreferenceDialog(
            title = strings.languageLabel,
            options = listOf(
                StayEaseAppPreferences.LANGUAGE_ENGLISH,
                StayEaseAppPreferences.LANGUAGE_KHMER,
            ),
            selectedOption = preferredLanguage,
            closeLabel = strings.close,
            onDismiss = { showLanguageDialog = false },
            onSelect = { chosen ->
                onPreferredLanguageChanged(chosen)
                showLanguageDialog = false
                val updatedPrefix = if (chosen == StayEaseAppPreferences.LANGUAGE_KHMER) {
                    "បានប្តូរភាសាទៅ"
                } else {
                    "Language set to"
                }
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("$updatedPrefix $chosen")
                }
            },
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = AppSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = strings.supportTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.supportDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Surface(
                        onClick = {
                            try {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+85523888999"))
                                context.startActivity(dialIntent)
                            } catch (_: Exception) {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Support hotline: +855 23 888 999")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = AppSurfaceSubtle,
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = strings.callSupport,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            try {
                                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:support@stayease.kh")
                                    putExtra(Intent.EXTRA_SUBJECT, "StayEase Support Request")
                                }
                                context.startActivity(emailIntent)
                            } catch (_: Exception) {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Support email: support@stayease.kh")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = AppSurfaceSubtle,
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = strings.emailSupport,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showHelpDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                ) {
                    Text(strings.done, color = Color.White)
                }
            },
        )
    }

    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPolicyDialog = false },
            containerColor = AppSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = strings.policyTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            },
            text = {
                Text(
                    text = strings.policyBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPolicyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                ) {
                    Text(strings.close, color = Color.White)
                }
            },
        )
    }

    if (showSignOutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirmDialog = false },
            containerColor = AppSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = strings.logOutConfirmTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            },
            text = {
                Text(
                    text = strings.logOutConfirmBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirmDialog = false }) {
                    Text(strings.cancel, color = TextSecondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirmDialog = false
                        onSignOutClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRejectedText),
                    shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                ) {
                    Text(strings.logOut, color = Color.White)
                }
            },
        )
    }
}

@Composable
private fun ProfileIdentityCard(
    user: User?,
    activeTripsCount: Int,
    savedStaysCount: Int,
    totalNights: Int,
    onTripsClick: () -> Unit,
    onSavedClick: () -> Unit,
    onSignInClick: () -> Unit,
) {
    val strings = LocalAppStrings.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
        color = AppSurface,
        border = BorderStroke(1.dp, BorderLight),
    ) {
        if (user != null) {
            val initials = remember(user.name) {
                user.name.trim()
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifBlank { "U" }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(StayEaseSpacing.md),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SoftSage,
                        modifier = Modifier.size(60.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleLarge,
                                color = ForestGreen,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (user.role == UserRole.ADMIN) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = SoftSage,
                                ) {
                                    Text(
                                        text = "Admin",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSoftSage,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }

                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = user.phone.ifBlank { "No phone number added" },
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (user.bio.isNotBlank()) {
                            Text(
                                text = user.bio,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                HorizontalDivider(color = DividerLight)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProfileStatCell(
                        value = activeTripsCount.toString(),
                        label = strings.statBookings,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onTripsClick)
                            .padding(vertical = 4.dp),
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .background(DividerLight),
                    )
                    ProfileStatCell(
                        value = savedStaysCount.toString(),
                        label = strings.statFavorites,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSavedClick)
                            .padding(vertical = 4.dp),
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .background(DividerLight),
                    )
                    ProfileStatCell(
                        value = totalNights.toString(),
                        label = strings.statNights,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onTripsClick)
                            .padding(vertical = 4.dp),
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = SoftSageLight,
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.PersonOutline,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
                Text(
                    text = strings.guestUser,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                Text(
                    text = strings.guestSignInPrompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onSignInClick,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(StayEaseSpacing.buttonHeight),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Login,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.signInOrRegister, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ProfileStatCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = ForestGreen,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SettingsSection(
    label: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
            modifier = Modifier.padding(start = 4.dp),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
            color = AppSurface,
            border = BorderStroke(1.dp, BorderLight),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailingValue: String? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(21.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailingValue != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = trailingValue,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(21.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ForestGreen,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = BorderLight,
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun EditProfileDialog(
    user: User,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, city: String, bio: String) -> Unit,
) {
    val strings = LocalAppStrings.current
    var name by rememberSaveable(user.id) { mutableStateOf(user.name) }
    var phone by rememberSaveable(user.id) { mutableStateOf(user.phone) }
    var city by rememberSaveable(user.id) { mutableStateOf(user.city) }
    var bio by rememberSaveable(user.id) { mutableStateOf(user.bio) }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ForestGreen,
        unfocusedBorderColor = BorderLight,
        focusedLabelColor = ForestGreen,
        cursorColor = ForestGreen,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = strings.editProfileTitle,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                    },
                    enabled = !isSaving,
                    label = { Text(strings.fullNameLabel) },
                    isError = nameError != null,
                    supportingText = nameError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    enabled = !isSaving,
                    label = { Text(strings.phoneNumberLabel) },
                    placeholder = { Text("+855 12 345 678") },
                    singleLine = true,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    enabled = !isSaving,
                    label = { Text(strings.cityDistrictLabel) },
                    placeholder = { Text("Phnom Penh, Cambodia") },
                    singleLine = true,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    enabled = !isSaving,
                    label = { Text(strings.aboutLabel) },
                    placeholder = { Text(strings.aboutPlaceholder) },
                    maxLines = 3,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text(strings.cancel, color = TextSecondary)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isBlank()) {
                        nameError = strings.enterNameError
                    } else {
                        onSave(name.trim(), phone.trim(), city.trim(), bio.trim())
                    }
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                    )
                } else {
                    Text(strings.save, color = Color.White)
                }
            }
        },
    )
}

@Composable
private fun SingleChoicePreferenceDialog(
    title: String,
    options: List<String>,
    selectedOption: String,
    closeLabel: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    subtitle: String? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(option) }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = option == selectedOption,
                            onClick = { onSelect(option) },
                            colors = RadioButtonDefaults.colors(selectedColor = ForestGreen),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (option == selectedOption) FontWeight.SemiBold else FontWeight.Normal,
                            color = TextPrimary,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(closeLabel, color = ForestGreen)
            }
        },
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "1. Profile - Signed In (Admin)")
@Composable
private fun ProfileSignedInAdminPreview() {
    val sampleAdmin = User(
        id = "admin-1",
        name = "Piseth Leang",
        email = "pisethleang6@gmail.com",
        role = UserRole.ADMIN,
        phone = "+855 12 888 999",
        city = "Phnom Penh, Cambodia",
        memberSince = "2026",
    )
    StayEaseTheme {
        ProfileScreenContent(
            currentUser = sampleAdmin,
            activeTripsCount = 3,
            savedStaysCount = 4,
            totalNightsBooked = 9,
            preferredCurrency = StayEaseAppPreferences.CURRENCY_USD,
            preferredLanguage = StayEaseAppPreferences.LANGUAGE_ENGLISH,
            bookingNotificationsEnabled = true,
            dealAlertsEnabled = true,
            onPreferredCurrencyChanged = {},
            onPreferredLanguageChanged = {},
            onBookingNotificationsToggled = {},
            onDealAlertsToggled = {},
            onUpdateUserProfile = { _, _, _, _, cb -> cb(Result.success(sampleAdmin)) },
            onOpenAdminPanel = {},
            onSignInClick = {},
            onSignOutClick = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "2. Profile - Guest")
@Composable
private fun ProfileGuestPreview() {
    StayEaseTheme {
        ProfileScreenContent(
            currentUser = null,
            activeTripsCount = 0,
            savedStaysCount = 0,
            totalNightsBooked = 0,
            preferredCurrency = StayEaseAppPreferences.CURRENCY_USD,
            preferredLanguage = StayEaseAppPreferences.LANGUAGE_ENGLISH,
            bookingNotificationsEnabled = true,
            dealAlertsEnabled = true,
            onPreferredCurrencyChanged = {},
            onPreferredLanguageChanged = {},
            onBookingNotificationsToggled = {},
            onDealAlertsToggled = {},
            onUpdateUserProfile = { _, _, _, _, _ -> },
            onOpenAdminPanel = {},
            onSignInClick = {},
            onSignOutClick = {},
        )
    }
}
