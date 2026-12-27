package com.example.stayease.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.User
import com.example.stayease.model.UserRole
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.CancelledRed
import com.example.stayease.ui.theme.CancelledRedBg
import com.example.stayease.ui.theme.CoralContainerLight
import com.example.stayease.ui.theme.DividerIvory
import com.example.stayease.ui.theme.InkPrimary
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.NavyContainerLight
import com.example.stayease.ui.theme.NavyPrimaryLight
import com.example.stayease.ui.theme.OnCoralContainerLight
import com.example.stayease.ui.theme.OutlineIvory
import com.example.stayease.ui.theme.StayCoral
import com.example.stayease.ui.theme.StayCoralDeep
import com.example.stayease.ui.theme.StayEaseTheme
import kotlinx.coroutines.launch

private val TextPrimary = InkPrimary
private val TextSecondary = InkSecondary
private val CardBorder = OutlineIvory
private val DividerHairline = DividerIvory

@Composable
fun ProfileScreen(
    viewModel: StayEaseViewModel,
    onBackClick: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onMyTripsClick: () -> Unit = {},
    onSavedStaysClick: () -> Unit = {},
    onExploreClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val savedListings by viewModel.savedListings.collectAsStateWithLifecycle()
    val preferredCurrency by viewModel.preferredCurrency.collectAsStateWithLifecycle()
    val preferredLanguage by viewModel.preferredLanguage.collectAsStateWithLifecycle()
    val bookingNotificationsEnabled by viewModel.bookingNotificationsEnabled.collectAsStateWithLifecycle()
    val dealAlertsEnabled by viewModel.dealAlertsEnabled.collectAsStateWithLifecycle()

    val confirmedBookings = bookings.filter { it.status == BookingStatus.CONFIRMED }
    val activeTripsCount = confirmedBookings.size
    val totalNightsBooked = confirmedBookings.sumOf { it.totalNights }

    ProfileScreenContent(
        currentUser = currentUser,
        activeTripsCount = activeTripsCount,
        savedStaysCount = savedListings.size,
        totalNightsBooked = totalNightsBooked,
        preferredCurrency = preferredCurrency,
        preferredLanguage = preferredLanguage,
        bookingNotificationsEnabled = bookingNotificationsEnabled,
        dealAlertsEnabled = dealAlertsEnabled,
        onPreferredCurrencyChanged = viewModel::onPreferredCurrencyChanged,
        onPreferredLanguageChanged = viewModel::onPreferredLanguageChanged,
        onBookingNotificationsToggled = viewModel::onBookingNotificationsToggled,
        onDealAlertsToggled = viewModel::onDealAlertsToggled,
        onUpdateUserProfile = { name, phone, city, bio, onResult ->
            viewModel.updateUserProfile(name, phone, city, bio, onResult)
        },
        onOpenAdminPanel = onOpenAdminPanel,
        onSignInClick = onSignInClick,
        onSignOutClick = onSignOutClick,
        onMyTripsClick = onMyTripsClick,
        onSavedStaysClick = onSavedStaysClick,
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
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showEditProfileDialog by rememberSaveable { mutableStateOf(false) }
    var showCurrencyDialog by rememberSaveable { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var showHelpDialog by rememberSaveable { mutableStateOf(false) }
    var showPolicyDialog by rememberSaveable { mutableStateOf(false) }
    var showSignOutConfirmDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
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
                .padding(innerPadding)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // 1. Minimal Top Title Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Profile",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        letterSpacing = (-0.5).sp,
                    )

                    if (currentUser != null) {
                        Surface(
                            onClick = { showEditProfileDialog = true },
                            shape = RoundedCornerShape(999.dp),
                            color = NavyContainerLight.copy(alpha = 0.7f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit profile",
                                    tint = NavyPrimaryLight,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Edit",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimaryLight,
                                )
                            }
                        }
                    }
                }
            }

            // 2. Unified Identity + Stats Card
            item {
                UnifiedProfileCard(
                    user = currentUser,
                    activeTripsCount = activeTripsCount,
                    savedStaysCount = savedStaysCount,
                    totalNights = totalNightsBooked,
                    onTripsClick = onMyTripsClick,
                    onSavedClick = onSavedStaysClick,
                    onSignInClick = onSignInClick,
                )
            }

            // 3. Compact Rewards Progress (Signed-In Only)
            if (currentUser != null) {
                item {
                    CompactRewardsCard(totalNights = totalNightsBooked)
                }
            }

            // 4. Account Section (Signed-In Only)
            if (currentUser != null) {
                item {
                    SettingsSection(label = "ACCOUNT") {
                        val personalSummary = listOfNotNull(
                            currentUser.phone.takeIf { it.isNotBlank() },
                            currentUser.city.takeIf { it.isNotBlank() },
                        ).joinToString(" · ").ifBlank { "Add phone & city" }

                        SettingsNavRow(
                            icon = Icons.Outlined.Person,
                            title = "Personal Information",
                            subtitle = personalSummary,
                            onClick = { showEditProfileDialog = true },
                        )

                        if (currentUser.role == UserRole.ADMIN) {
                            HorizontalDivider(
                                color = DividerHairline,
                                modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                            )
                            SettingsNavRow(
                                icon = Icons.Default.AdminPanelSettings,
                                title = "Admin Panel",
                                subtitle = "Manage listings & bookings",
                                iconTint = StayCoralDeep,
                                onClick = onOpenAdminPanel,
                            )
                        }
                    }
                }
            }

            // 5. Preferences Section
            item {
                SettingsSection(label = "PREFERENCES") {
                    SettingsNavRow(
                        icon = Icons.Outlined.AttachMoney,
                        title = "Currency",
                        trailingValue = preferredCurrency,
                        onClick = { showCurrencyDialog = true },
                    )
                    HorizontalDivider(
                        color = DividerHairline,
                        modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                    )
                    SettingsNavRow(
                        icon = Icons.Outlined.Language,
                        title = "Language",
                        trailingValue = preferredLanguage,
                        onClick = { showLanguageDialog = true },
                    )
                    HorizontalDivider(
                        color = DividerHairline,
                        modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                    )
                    SettingsSwitchRow(
                        icon = Icons.Outlined.Notifications,
                        title = "Booking Reminders",
                        checked = bookingNotificationsEnabled,
                        onCheckedChange = onBookingNotificationsToggled,
                    )
                    HorizontalDivider(
                        color = DividerHairline,
                        modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                    )
                    SettingsSwitchRow(
                        icon = Icons.Outlined.LocalOffer,
                        title = "Deals & Seasonal Offers",
                        checked = dealAlertsEnabled,
                        onCheckedChange = onDealAlertsToggled,
                    )
                }
            }

            // 6. Support Section
            item {
                SettingsSection(label = "SUPPORT") {
                    SettingsNavRow(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = "Help Center & 24/7 Support",
                        onClick = { showHelpDialog = true },
                    )
                    HorizontalDivider(
                        color = DividerHairline,
                        modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                    )
                    SettingsNavRow(
                        icon = Icons.Outlined.Policy,
                        title = "Cancellation & Privacy Policy",
                        onClick = { showPolicyDialog = true },
                    )
                }
            }

            // 7. Sign Out & Quiet App Version Footer
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (currentUser != null) {
                        Surface(
                            onClick = { showSignOutConfirmDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = CancelledRedBg.copy(alpha = 0.7f),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                                    contentDescription = null,
                                    tint = CancelledRed,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Sign Out",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CancelledRed,
                                )
                            }
                        }
                    }

                    Text(
                        text = "StayEase · Version 1.0.0",
                        fontSize = 12.sp,
                        color = TextSecondary.copy(alpha = 0.75f),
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
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, phone, city, bio ->
                onUpdateUserProfile(name, phone, city, bio) { result ->
                    result.onSuccess {
                        showEditProfileDialog = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Profile updated")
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
            title = "Currency",
            options = listOf("USD ($)", "KHR (៛)"),
            selectedOption = preferredCurrency,
            onDismiss = { showCurrencyDialog = false },
            onSelect = { chosen ->
                onPreferredCurrencyChanged(chosen)
                showCurrencyDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Currency set to $chosen")
                }
            },
        )
    }

    if (showLanguageDialog) {
        SingleChoicePreferenceDialog(
            title = "Language",
            options = listOf("English", "ភាសាខ្មែរ (Khmer)"),
            selectedOption = preferredLanguage,
            onDismiss = { showLanguageDialog = false },
            onSelect = { chosen ->
                onPreferredLanguageChanged(chosen)
                showLanguageDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Language set to $chosen")
                }
            },
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "StayEase 24/7 Support",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Need help with a reservation, check-in time, or special request? Our team is available anytime.",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        lineHeight = 20.sp,
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BackgroundLight,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Hotline: +855 23 900 888",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimaryLight,
                            )
                            Text(
                                text = "Email: support@stayease.kh",
                                fontSize = 13.sp,
                                color = TextPrimary,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showHelpDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimaryLight),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Done", color = Color.White)
                }
            },
        )
    }

    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPolicyDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Cancellation & Privacy",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
            },
            text = {
                Text(
                    text = "• Free cancellation up to 24–48 hours before check-in on most stays.\n\n" +
                        "• Instant booking confirmation with transparent nightly pricing.\n\n" +
                        "• Your personal contact info is only shared with your host after booking.",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    lineHeight = 20.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPolicyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimaryLight),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Close", color = Color.White)
                }
            },
        )
    }

    if (showSignOutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirmDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Sign out?",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
            },
            text = {
                Text(
                    text = "You can sign back in anytime to access your trips and saved stays.",
                    fontSize = 14.sp,
                    color = TextSecondary,
                )
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirmDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirmDialog = false
                        onSignOutClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CancelledRed),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Sign Out", color = Color.White)
                }
            },
        )
    }
}

@Composable
private fun UnifiedProfileCard(
    user: User?,
    activeTripsCount: Int,
    savedStaysCount: Int,
    totalNights: Int,
    onTripsClick: () -> Unit,
    onSavedClick: () -> Unit,
    onSignInClick: () -> Unit,
) {
    val initials = remember(user?.name) {
        val parts = user?.name?.trim()?.split(" ")?.filter { it.isNotBlank() }.orEmpty()
        when {
            parts.isEmpty() -> "GE"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts.first().first()}${parts.last().first()}".uppercase()
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Identity Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(NavyPrimaryLight)
                            .border(2.dp, StayCoral, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (user != null) {
                            Text(
                                text = initials,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.AccountCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = user?.name ?: "Guest Traveller",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )

                            if (user != null) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = CoralContainerLight,
                                ) {
                                    Text(
                                        text = if (user.role == UserRole.ADMIN) "Admin" else "Member",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = OnCoralContainerLight,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = user?.email ?: "Sign in to sync bookings & rewards",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (user != null) {
                    // Compact location & phone strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = user.city,
                                fontSize = 12.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (user.phone.isNotBlank()) {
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
                                    text = user.phone,
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    if (user.bio.isNotBlank()) {
                        Text(
                            text = user.bio,
                            fontSize = 13.sp,
                            color = TextPrimary.copy(alpha = 0.8f),
                            lineHeight = 18.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else {
                    Button(
                        onClick = onSignInClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimaryLight),
                    ) {
                        Text(
                            text = "Sign In or Create Account",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
            }

            HorizontalDivider(color = DividerHairline)

            // Integrated 3-Column Stats Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProfileStatCell(
                    value = activeTripsCount.toString(),
                    label = "Trips",
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onTripsClick)
                        .padding(vertical = 4.dp),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(26.dp)
                        .background(DividerHairline)
                )
                ProfileStatCell(
                    value = savedStaysCount.toString(),
                    label = "Saved",
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSavedClick)
                        .padding(vertical = 4.dp),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(26.dp)
                        .background(DividerHairline)
                )
                ProfileStatCell(
                    value = totalNights.toString(),
                    label = "Nights",
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp),
                )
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
    ) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = NavyPrimaryLight,
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary,
        )
    }
}

@Composable
private fun CompactRewardsCard(totalNights: Int) {
    val targetNights = 5
    val progress = (totalNights.toFloat() / targetNights.toFloat()).coerceIn(0f, 1f)
    val remaining = (targetNights - totalNights).coerceAtLeast(0)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFFF8F5),
        border = BorderStroke(1.dp, CoralContainerLight),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = StayCoral,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        text = "Stayease Rewards",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OnCoralContainerLight,
                    )
                }
                Text(
                    text = "${totalNights.coerceAtMost(targetNights)}/$targetNights nights",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StayCoralDeep,
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = StayCoral,
                trackColor = CoralContainerLight,
            )

            Text(
                text = if (remaining == 0) {
                    "10% member discount unlocked for your next stay"
                } else {
                    "$remaining more ${if (remaining == 1) "night" else "nights"} to unlock 10% off your next stay"
                },
                fontSize = 12.sp,
                color = OnCoralContainerLight.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun SettingsSection(
    label: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CardBorder),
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
    iconTint: Color = NavyPrimaryLight,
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
            tint = iconTint,
            modifier = Modifier.size(21.dp),
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (trailingValue != null) {
            Text(
                text = trailingValue,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.width(6.dp))
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = OutlineIvory,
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
            tint = NavyPrimaryLight,
            modifier = Modifier.size(21.dp),
        )

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = StayCoral,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = OutlineIvory,
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun EditProfileDialog(
    user: User,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, city: String, bio: String) -> Unit,
) {
    var name by rememberSaveable(user.id) { mutableStateOf(user.name) }
    var phone by rememberSaveable(user.id) { mutableStateOf(user.phone) }
    var city by rememberSaveable(user.id) { mutableStateOf(user.city) }
    var bio by rememberSaveable(user.id) { mutableStateOf(user.bio) }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NavyPrimaryLight,
        focusedLabelColor = NavyPrimaryLight,
        cursorColor = NavyPrimaryLight,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Edit Profile",
                fontWeight = FontWeight.Bold,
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
                    label = { Text("Full Name") },
                    isError = nameError != null,
                    supportingText = nameError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    placeholder = { Text("+855 12 345 678") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Home City") },
                    placeholder = { Text("Phnom Penh, Cambodia") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Travel Bio") },
                    placeholder = { Text("Short note for your hosts") },
                    maxLines = 3,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isBlank()) {
                        nameError = "Please enter your name"
                    } else {
                        onSave(name, phone, city, bio)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimaryLight),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("Save", color = Color.White)
            }
        },
    )
}

@Composable
private fun SingleChoicePreferenceDialog(
    title: String,
    options: List<String>,
    selectedOption: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
            )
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
                            colors = RadioButtonDefaults.colors(selectedColor = NavyPrimaryLight),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = option,
                            fontSize = 15.sp,
                            fontWeight = if (option == selectedOption) FontWeight.SemiBold else FontWeight.Normal,
                            color = TextPrimary,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = NavyPrimaryLight)
            }
        },
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "1. Profile - Signed In (Admin)")
@Composable
private fun ProfileSignedInAdminPreview() {
    StayEaseTheme {
        ProfileScreenContent(
            currentUser = User(
                id = "admin-1",
                name = "Piseth Leang",
                email = "pisethleang6@gmail.com",
                role = UserRole.ADMIN,
                phone = "+855 12 888 999",
                city = "Phnom Penh, Cambodia",
                memberSince = "2026",
            ),
            activeTripsCount = 3,
            savedStaysCount = 4,
            totalNightsBooked = 8,
            preferredCurrency = "USD ($)",
            preferredLanguage = "English",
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

@Preview(showBackground = true, showSystemUi = true, name = "2. Profile - Guest")
@Composable
private fun ProfileGuestPreview() {
    StayEaseTheme {
        ProfileScreenContent(
            currentUser = null,
            activeTripsCount = 0,
            savedStaysCount = 0,
            totalNightsBooked = 0,
            preferredCurrency = "USD ($)",
            preferredLanguage = "English",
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
