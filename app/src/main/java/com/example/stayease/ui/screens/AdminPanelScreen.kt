package com.example.stayease.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Cottage
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.stayease.R
import com.example.stayease.model.Booking
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.model.RoomOption
import com.example.stayease.model.StayType
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.BookingCardItem
import com.example.stayease.ui.components.StayEaseLogoMark
import com.example.stayease.ui.components.StayEaseWordmark
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.CancelledRed
import com.example.stayease.ui.theme.CancelledRedBg
import com.example.stayease.ui.theme.ConfirmedGreen
import com.example.stayease.ui.theme.ConfirmedGreenBg
import com.example.stayease.ui.theme.CoralContainerLight
import com.example.stayease.ui.theme.DividerIvory
import com.example.stayease.ui.theme.InkPrimary
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.NavyContainerLight
import com.example.stayease.ui.theme.NavyGradientEnd
import com.example.stayease.ui.theme.NavyGradientStart
import com.example.stayease.ui.theme.NavyPrimaryLight
import com.example.stayease.ui.theme.OnCoralContainerLight
import com.example.stayease.ui.theme.OnNavyContainerLight
import com.example.stayease.ui.theme.OnNavyPrimaryLight
import com.example.stayease.ui.theme.OnSlateContainerLight
import com.example.stayease.ui.theme.OnSurfaceVariantLight
import com.example.stayease.ui.theme.OutlineIvory
import com.example.stayease.ui.theme.SlateSecondaryLight
import com.example.stayease.ui.theme.StayCoral
import com.example.stayease.ui.theme.StayCoralDeep
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.StayNavy
import com.example.stayease.ui.theme.SurfaceLight
import com.example.stayease.ui.theme.SurfaceVariantLight
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    modifier: Modifier = Modifier,
    viewModel: StayEaseViewModel = viewModel(),
    onBrowseAsTraveller: () -> Unit = {},
    onPreviewListing: (Listing) -> Unit = {},
    onSignOut: () -> Unit = {},
    initialTabIndex: Int = 0,
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val listings by viewModel.allListings.collectAsStateWithLifecycle()
    val bookings by viewModel.allBookings.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(initialTabIndex) }
    var editingListing by remember { mutableStateOf<Listing?>(null) }
    var showListingDialog by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var isSavingListing by remember { mutableStateOf(false) }
    var listingToDelete by remember { mutableStateOf<Listing?>(null) }
    var bookingToCancel by remember { mutableStateOf<Booking?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val availableCount = listings.count { it.isAvailable }
    val confirmedBookings = bookings.filter { it.status == BookingStatus.CONFIRMED }
    val totalRevenueUsd = confirmedBookings.sumOf { it.totalPriceUsd }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = StayNavy,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White,
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StayEaseLogoMark(size = 34.dp)
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                StayEaseWordmark(fontSize = 19.sp, onDarkSurface = true)
                                Text(
                                    text = "Admin",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.88f),
                                )
                            }
                            Text(
                                text = "Manage listings & guest arrivals",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        onClick = onBrowseAsTraveller,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = "Browse as Traveller",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = onSignOut) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign Out",
                            tint = Color.White,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            if (selectedTabIndex == 0) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingListing = null
                        showListingDialog = true
                    },
                    containerColor = StayCoral,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(
                            text = "Create Room",
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // KPI Summary Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BackgroundLight)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AdminMetricCard(
                    value = "$availableCount/${listings.size}",
                    label = "Listings",
                    onClick = { selectedTabIndex = 0 },
                    modifier = Modifier.weight(1f),
                )
                AdminMetricCard(
                    value = confirmedBookings.size.toString(),
                    label = "Confirmed",
                    onClick = { selectedTabIndex = 1 },
                    modifier = Modifier.weight(1f),
                )
                AdminMetricCard(
                    value = formatUsd(totalRevenueUsd),
                    label = "Revenue",
                    isHighlighted = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    modifier = Modifier.weight(1f),
                )
            }

            // Tab Bar
            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = SurfaceLight,
                contentColor = NavyPrimaryLight,
                indicator = {
                    TabRowDefaults.PrimaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTabIndex, matchContentSize = true),
                        color = if (selectedTabIndex == 2) StayCoral else NavyPrimaryLight,
                    )
                },
                divider = {
                    HorizontalDivider(color = SurfaceVariantLight)
                },
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = {
                        Text(
                            text = "Listings (${listings.size})",
                            fontWeight = if (selectedTabIndex == 0) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    },
                    selectedContentColor = NavyPrimaryLight,
                    unselectedContentColor = NavyPrimaryLight.copy(alpha = 0.78f),
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = {
                        Text(
                            text = "Bookings (${bookings.size})",
                            fontWeight = if (selectedTabIndex == 1) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    },
                    selectedContentColor = NavyPrimaryLight,
                    unselectedContentColor = NavyPrimaryLight.copy(alpha = 0.78f),
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = {
                        Text(
                            text = "Income",
                            fontWeight = if (selectedTabIndex == 2) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    },
                    selectedContentColor = StayCoralDeep,
                    unselectedContentColor = NavyPrimaryLight.copy(alpha = 0.78f),
                )
            }

            when (selectedTabIndex) {
                0 -> {
                    if (listings.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "No properties in Firestore yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary,
                                )
                                Text(
                                    text = "Tap Create Room below or load the 6 starter Cambodia stays in one tap.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                    textAlign = TextAlign.Center,
                                )
                                Button(
                                    onClick = {
                                        viewModel.seedStarterListingsIfEmpty { result ->
                                            coroutineScope.launch {
                                                result.onSuccess { count ->
                                                    snackbarHostState.showSnackbar(
                                                        if (count > 0) "Seeded $count starter stays to Firestore!"
                                                        else "Listings already exist."
                                                    )
                                                }.onFailure { err ->
                                                    snackbarHostState.showSnackbar(
                                                        err.message ?: "Failed to seed starter stays."
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = StayNavy,
                                        contentColor = Color.White,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("Seed Starter Stays", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 14.dp,
                                bottom = 96.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(listings, key = { it.id }) { item ->
                                AdminListingCard(
                                    listing = item,
                                    onToggleAvailability = { available ->
                                        viewModel.toggleListingAvailability(item.id, available)
                                    },
                                    onPreviewClick = {
                                        onPreviewListing(item)
                                    },
                                    onEditClick = {
                                        editingListing = item
                                        saveError = null
                                        showListingDialog = true
                                    },
                                    onDeleteClick = {
                                        listingToDelete = item
                                    },
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (bookings.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No guest bookings yet.",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkSecondary,
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                        ) {
                            items(bookings, key = { it.id }) { booking ->
                                BookingCardItem(
                                    booking = booking,
                                    showGuestDetails = true,
                                    onCancelClick = {
                                        bookingToCancel = booking
                                    },
                                )
                            }
                        }
                    }
                }
                else -> {
                    AdminIncomeAnalyticsContent(
                        bookings = bookings,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    bookingToCancel?.let { booking ->
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Cancel booking",
                    tint = CancelledRed,
                    modifier = Modifier.size(28.dp),
                )
            },
            title = {
                Text(
                    text = "Cancel Guest Booking?",
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
            },
            text = {
                Text(
                    text = "Cancel ${booking.guestName}'s reservation at ${booking.listingTitle} (${booking.roomName.ifBlank { "Room" }}, Ref: ${booking.referenceCode})?",
                    color = InkSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        bookingToCancel = null
                        viewModel.cancelBooking(booking.id) { result ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    if (result.isSuccess) {
                                        "Booking ${booking.referenceCode} cancelled."
                                    } else {
                                        "Could not cancel booking ${booking.referenceCode}. Please try again."
                                    },
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CancelledRed),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Cancel Booking", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) {
                    Text("Keep", color = NavyPrimaryLight, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }

    listingToDelete?.let { listing ->
        AlertDialog(
            onDismissRequest = { listingToDelete = null },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete property",
                    tint = CancelledRed,
                    modifier = Modifier.size(28.dp),
                )
            },
            title = {
                Text(
                    text = "Delete Property?",
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
            },
            text = {
                Text(
                    text = "Remove \"${listing.title}\" and all ${listing.effectiveRooms.size} room options from StayEase? This cannot be undone.",
                    color = InkSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val deletedTitle = listing.title
                        listingToDelete = null
                        viewModel.deleteListing(listing.id) { result ->
                            coroutineScope.launch {
                                if (result.isSuccess) {
                                    snackbarHostState.showSnackbar("Deleted \"$deletedTitle\".")
                                } else {
                                    snackbarHostState.showSnackbar(
                                        result.exceptionOrNull()?.message ?: "Failed to delete listing."
                                    )
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CancelledRed),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { listingToDelete = null }) {
                    Text("Cancel", color = NavyPrimaryLight, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }

    if (showListingDialog) {
        ListingEditorDialog(
            initial = editingListing,
            defaultHostName = currentUser?.name?.takeIf { it.isNotBlank() } ?: "StayEase Host",
            isSaving = isSavingListing,
            externalError = saveError,
            onClearExternalError = { saveError = null },
            onDismiss = {
                if (!isSavingListing) {
                    saveError = null
                    showListingDialog = false
                }
            },
            onSave = { updated ->
                saveError = null
                isSavingListing = true
                viewModel.saveListing(updated) { result ->
                    isSavingListing = false
                    if (result.isSuccess) {
                        showListingDialog = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                if (editingListing == null) "Published \"${updated.title}\"." else "Saved changes to \"${updated.title}\"."
                            )
                        }
                    } else {
                        saveError = result.exceptionOrNull()?.message ?: "Could not save property. Please try again."
                    }
                }
            },
        )
    }
}

@Composable
private fun AdminMetricCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    onClick: () -> Unit = {},
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (isHighlighted) CoralContainerLight else NavyContainerLight.copy(alpha = 0.55f),
        border = if (isHighlighted) BorderStroke(1.dp, StayCoral) else null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (isHighlighted) OnCoralContainerLight else NavyPrimaryLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isHighlighted) StayCoralDeep else OnSurfaceVariantLight,
            )
        }
    }
}

private data class MonthlyIncomePoint(
    val yearMonth: YearMonth,
    val shortLabel: String,
    val fullLabel: String,
    val revenueUsd: Int,
    val confirmedCount: Int,
    val cancelledCount: Int,
    val nightsCount: Int,
)

private fun buildMonthlyIncomeSeries(
    bookings: List<Booking>,
    monthCount: Int,
): List<MonthlyIncomePoint> {
    val currentYm = YearMonth.now()
    val latestBookingYm = bookings
        .filter { it.status == BookingStatus.CONFIRMED }
        .maxOfOrNull { YearMonth.from(it.checkInDate) }
        ?: currentYm
    val endYm = if (latestBookingYm.isAfter(currentYm)) latestBookingYm else currentYm
    val shortFmt = DateTimeFormatter.ofPattern("MMM", Locale.US)
    val fullFmt = DateTimeFormatter.ofPattern("MMM yyyy", Locale.US)

    val byMonth = bookings.groupBy { YearMonth.from(it.checkInDate) }

    return (monthCount - 1 downTo 0).map { offset ->
        val ym = endYm.minusMonths(offset.toLong())
        val monthBookings = byMonth[ym].orEmpty()
        val confirmed = monthBookings.filter { it.status == BookingStatus.CONFIRMED }
        val cancelled = monthBookings.count { it.status == BookingStatus.CANCELLED }
        MonthlyIncomePoint(
            yearMonth = ym,
            shortLabel = ym.format(shortFmt),
            fullLabel = ym.format(fullFmt),
            revenueUsd = confirmed.sumOf { it.totalPriceUsd },
            confirmedCount = confirmed.size,
            cancelledCount = cancelled,
            nightsCount = confirmed.sumOf { it.totalNights },
        )
    }
}

private fun formatUsd(amount: Int): String {
    return String.format(Locale.US, "$%,d", amount)
}

@Composable
private fun AdminIncomeAnalyticsContent(
    bookings: List<Booking>,
    modifier: Modifier = Modifier,
) {
    var selectedRangeMonths by remember { mutableIntStateOf(6) }
    val monthlySeries = remember(bookings, selectedRangeMonths) {
        buildMonthlyIncomeSeries(bookings, selectedRangeMonths)
    }

    var selectedMonthYm by remember(monthlySeries) {
        val currentYm = YearMonth.now()
        val defaultSelection = monthlySeries.firstOrNull { it.yearMonth == currentYm }?.yearMonth
            ?: monthlySeries.lastOrNull { it.revenueUsd > 0 }?.yearMonth
            ?: monthlySeries.lastOrNull()?.yearMonth
        mutableStateOf(defaultSelection)
    }

    val selectedPoint = monthlySeries.firstOrNull { it.yearMonth == selectedMonthYm }
        ?: monthlySeries.lastOrNull()
    val selectedIndex = monthlySeries.indexOfFirst { it.yearMonth == selectedPoint?.yearMonth }
    val prevPoint = if (selectedIndex > 0) monthlySeries[selectedIndex - 1] else null

    val periodRevenue = monthlySeries.sumOf { it.revenueUsd }
    val periodConfirmedBookings = monthlySeries.sumOf { it.confirmedCount }
    val periodNights = monthlySeries.sumOf { it.nightsCount }
    val avgMonthlyRevenue = if (monthlySeries.isNotEmpty()) periodRevenue / monthlySeries.size else 0
    val bestMonth = monthlySeries.maxByOrNull { it.revenueUsd }
    val avgBookingValue = if (periodConfirmedBookings > 0) periodRevenue / periodConfirmedBookings else 0

    val momChangePercent: Int? = if (selectedPoint != null && prevPoint != null && prevPoint.revenueUsd > 0) {
        (((selectedPoint.revenueUsd - prevPoint.revenueUsd).toDouble() / prevPoint.revenueUsd) * 100).toInt()
    } else {
        null
    }

    val confirmedInPeriod = remember(bookings, monthlySeries) {
        val validMonths = monthlySeries.map { it.yearMonth }.toSet()
        bookings.filter {
            it.status == BookingStatus.CONFIRMED && YearMonth.from(it.checkInDate) in validMonths
        }
    }
    val categoryBreakdown = remember(confirmedInPeriod) {
        StayType.entries.map { type ->
            val items = confirmedInPeriod.filter { it.listingType == type }
            Triple(type, items.sumOf { it.totalPriceUsd }, items.size)
        }.sortedByDescending { it.second }
    }

    LazyColumn(
        modifier = modifier.background(BackgroundLight),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Period Range Selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Income Overview",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                    )
                    val rangeText = if (monthlySeries.size >= 2) {
                        "${monthlySeries.first().fullLabel} – ${monthlySeries.last().fullLabel}"
                    } else {
                        monthlySeries.firstOrNull()?.fullLabel.orEmpty()
                    }
                    Text(
                        text = rangeText,
                        fontSize = 12.sp,
                        color = InkSecondary,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceVariantLight,
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        listOf(6 to "6M", 12 to "12M").forEach { (months, label) ->
                            val isSelected = selectedRangeMonths == months
                            Surface(
                                onClick = { selectedRangeMonths = months },
                                shape = RoundedCornerShape(9.dp),
                                color = if (isSelected) StayNavy else Color.Transparent,
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else InkPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Hero Income Summary Banner (Deep Harbor Navy)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = StayNavy,
                shadowElevation = 3.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(NavyGradientStart, NavyGradientEnd)
                            )
                        )
                        .padding(18.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Total Confirmed Income (${selectedRangeMonths}M)",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.78f),
                                )
                                Text(
                                    text = formatUsd(periodRevenue),
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    letterSpacing = (-0.8).sp,
                                )
                            }

                            if (momChangePercent != null) {
                                val isPositive = momChangePercent >= 0
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isPositive) {
                                        ConfirmedGreenBg
                                    } else {
                                        CancelledRedBg
                                    },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isPositive) {
                                                Icons.AutoMirrored.Filled.TrendingUp
                                            } else {
                                                Icons.AutoMirrored.Filled.TrendingDown
                                            },
                                            contentDescription = null,
                                            tint = if (isPositive) ConfirmedGreen else CancelledRed,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "${if (isPositive) "+" else ""}$momChangePercent% MoM",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPositive) ConfirmedGreen else CancelledRed,
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            IncomeHeroStat(
                                label = "Avg / Month",
                                value = "$$avgMonthlyRevenue",
                                modifier = Modifier.weight(1f),
                            )
                            IncomeHeroStat(
                                label = "Best Month",
                                value = bestMonth?.takeIf { it.revenueUsd > 0 }?.let {
                                    "${it.shortLabel} ($${it.revenueUsd})"
                                } ?: "—",
                                modifier = Modifier.weight(1.2f),
                            )
                            IncomeHeroStat(
                                label = "Avg Booking",
                                value = "$$avgBookingValue",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // 3. Interactive Monthly Income Bar Graph Card
        item {
            MonthlyIncomeBarChartCard(
                series = monthlySeries,
                selectedMonthYm = selectedPoint?.yearMonth,
                onSelectMonth = { selectedMonthYm = it },
                isScrollable = selectedRangeMonths > 6,
            )
        }

        // 4. Income by Stay Category Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, OutlineIvory),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Income by Stay Type",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                        Text(
                            text = "$periodNights nights total",
                            fontSize = 12.sp,
                            color = InkSecondary,
                        )
                    }

                    categoryBreakdown.forEach { (type, revenue, count) ->
                        val share = if (periodRevenue > 0) {
                            revenue.toFloat() / periodRevenue.toFloat()
                        } else {
                            0f
                        }
                        val pct = (share * 100).toInt()
                        val barColor = when (type) {
                            StayType.HOTEL -> StayNavy
                            StayType.HOMESTAY -> StayCoral
                            StayType.GUESTHOUSE -> SlateSecondaryLight
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(barColor)
                                    )
                                    Text(
                                        text = "${type.label} ($count)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkPrimary,
                                    )
                                }
                                Text(
                                    text = "$$revenue · $pct%",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { share.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = barColor,
                                trackColor = BackgroundLight,
                            )
                        }
                    }
                }
            }
        }

        // 5. Monthly Breakdown List Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, OutlineIvory),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                ) {
                    Text(
                        text = "Monthly Breakdown",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val reversed = monthlySeries.reversed()
                    reversed.forEachIndexed { idx, point ->
                        val isSelected = point.yearMonth == selectedPoint?.yearMonth
                        val chronologicalIndex = monthlySeries.size - 1 - idx
                        val previous = if (chronologicalIndex > 0) {
                            monthlySeries[chronologicalIndex - 1]
                        } else {
                            null
                        }
                        val deltaPct = if (previous != null && previous.revenueUsd > 0) {
                            (((point.revenueUsd - previous.revenueUsd).toDouble() / previous.revenueUsd) * 100).toInt()
                        } else {
                            null
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isSelected) CoralContainerLight.copy(alpha = 0.55f) else Color.Transparent
                                )
                                .clickable { selectedMonthYm = point.yearMonth }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = point.fullLabel,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) OnCoralContainerLight else InkPrimary,
                                )
                                Text(
                                    text = "${point.confirmedCount} bookings · ${point.nightsCount} nights" +
                                        if (point.cancelledCount > 0) " · ${point.cancelledCount} cancelled" else "",
                                    fontSize = 12.sp,
                                    color = InkSecondary,
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (deltaPct != null) {
                                    val up = deltaPct >= 0
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (up) ConfirmedGreenBg else CancelledRedBg,
                                    ) {
                                        Text(
                                            text = "${if (up) "+" else ""}$deltaPct%",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (up) ConfirmedGreen else CancelledRed,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "$${point.revenueUsd}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) StayCoralDeep else StayNavy,
                                )
                            }
                        }

                        if (idx < reversed.lastIndex) {
                            HorizontalDivider(
                                color = DividerIvory,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IncomeHeroStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.72f),
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MonthlyIncomeBarChartCard(
    series: List<MonthlyIncomePoint>,
    selectedMonthYm: YearMonth?,
    onSelectMonth: (YearMonth) -> Unit,
    isScrollable: Boolean,
) {
    val maxRevenue = (series.maxOfOrNull { it.revenueUsd } ?: 0).coerceAtLeast(100)
    // Round Y-axis ceiling to a clean $50 increment
    val yAxisMax = (((maxRevenue + 49) / 50) * 50).coerceAtLeast(100)
    val selectedPoint = series.firstOrNull { it.yearMonth == selectedMonthYm } ?: series.lastOrNull()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineIvory),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        tint = StayCoral,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Monthly Income",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                    )
                }

                if (selectedPoint != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = CoralContainerLight,
                    ) {
                        Text(
                            text = "${selectedPoint.fullLabel}: $${selectedPoint.revenueUsd}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnCoralContainerLight,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            // Bar Chart Plot Area
            val chartHeight = 168.dp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
            ) {
                // Y-Axis Labels
                Column(
                    modifier = Modifier
                        .height(chartHeight)
                        .padding(end = 8.dp, top = 16.dp, bottom = 22.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(text = "$$yAxisMax", fontSize = 10.sp, color = InkSecondary)
                    Text(text = "$${yAxisMax / 2}", fontSize = 10.sp, color = InkSecondary)
                    Text(text = "$0", fontSize = 10.sp, color = InkSecondary)
                }

                // Dashed Grid + Interactive Bars
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(chartHeight),
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 20.dp, bottom = 24.dp),
                    ) {
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        listOf(0f, 0.5f, 1f).forEach { fraction ->
                            val y = size.height * fraction
                            drawLine(
                                color = OutlineIvory,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = if (fraction < 1f) dashEffect else null,
                            )
                        }
                    }

                    val barsRowModifier = if (isScrollable) {
                        Modifier
                            .fillMaxSize()
                            .horizontalScroll(rememberScrollState())
                    } else {
                        Modifier.fillMaxSize()
                    }

                    Row(
                        modifier = barsRowModifier,
                        horizontalArrangement = if (isScrollable) {
                            Arrangement.spacedBy(10.dp)
                        } else {
                            Arrangement.SpaceEvenly
                        },
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        series.forEach { point ->
                            val isSelected = point.yearMonth == selectedPoint?.yearMonth
                            val targetFraction = (point.revenueUsd.toFloat() / yAxisMax.toFloat()).coerceIn(0f, 1f)
                            val animatedFraction by animateFloatAsState(
                                targetValue = targetFraction,
                                animationSpec = tween(durationMillis = 450),
                                label = "incomeBarHeight",
                            )

                            val colModifier = if (isScrollable) {
                                Modifier
                                    .width(42.dp)
                                    .fillMaxHeight()
                            } else {
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            }

                            Column(
                                modifier = colModifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectMonth(point.yearMonth) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Text(
                                    text = if (point.revenueUsd > 0) "$${point.revenueUsd}" else "",
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) StayCoralDeep else InkSecondary,
                                    maxLines = 1,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    val barFraction = if (point.revenueUsd > 0) {
                                        animatedFraction.coerceAtLeast(0.06f)
                                    } else {
                                        0.03f
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(if (isScrollable) 22.dp else 26.dp)
                                            .fillMaxHeight(barFraction)
                                            .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                            .background(
                                                when {
                                                    isSelected -> StayCoral
                                                    point.revenueUsd > 0 -> StayNavy
                                                    else -> OutlineIvory
                                                }
                                            )
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = point.shortLabel,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) StayCoralDeep else InkSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Selected Month Detail Footer
            if (selectedPoint != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = BackgroundLight,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${selectedPoint.fullLabel} Summary",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                            )
                            Text(
                                text = "${selectedPoint.confirmedCount} confirmed · ${selectedPoint.nightsCount} nights" +
                                    if (selectedPoint.cancelledCount > 0) {
                                        " · ${selectedPoint.cancelledCount} cancelled"
                                    } else {
                                        ""
                                    },
                                fontSize = 11.sp,
                                color = InkSecondary,
                            )
                        }
                        Text(
                            text = "$${selectedPoint.revenueUsd}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StayCoralDeep,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminListingCard(
    listing: Listing,
    onToggleAvailability: (Boolean) -> Unit,
    onPreviewClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon: ImageVector = when (listing.type) {
        StayType.HOTEL -> Icons.Default.Hotel
        StayType.GUESTHOUSE -> Icons.Default.Apartment
        StayType.HOMESTAY -> Icons.Default.Cottage
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = SurfaceLight,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(NavyContainerLight)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    NavyPrimaryLight,
                                    NavyPrimaryLight.copy(alpha = 0.78f),
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val primaryPhoto = listing.primaryPhoto
                    if (primaryPhoto != null) {
                        AsyncImage(
                            model = primaryPhoto,
                            contentDescription = listing.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                        if (listing.allPhotos.size > 1) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp),
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Black.copy(alpha = 0.65f),
                            ) {
                                Text(
                                    text = "${listing.allPhotos.size}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = OnNavyPrimaryLight.copy(alpha = 0.9f),
                                modifier = Modifier.size(36.dp),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = listing.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnNavyPrimaryLight.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NavyContainerLight,
                        ) {
                            Text(
                                text = listing.type.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OnNavyContainerLight,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        if (listing.isPromotion) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StayCoral,
                            ) {
                                Text(
                                    text = "-${listing.discountPercent}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                )
                            }
                        }
                        if (listing.isFeatured) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ConfirmedGreenBg,
                            ) {
                                Text(
                                    text = "Featured",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ConfirmedGreen,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnSlateContainerLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Text(
                        text = "${listing.city} · From $${listing.pricePerNightUsd}/night · ${listing.availableRooms.size}/${listing.effectiveRooms.size} rooms",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariantLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = SurfaceVariantLight)

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = listing.isAvailable,
                        onCheckedChange = onToggleAvailability,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnNavyPrimaryLight,
                            checkedTrackColor = NavyPrimaryLight,
                            uncheckedThumbColor = SurfaceLight,
                            uncheckedTrackColor = SurfaceVariantLight,
                        ),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (listing.isAvailable) "Bookable" else "Paused",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OnSlateContainerLight,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onPreviewClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, OutlineIvory),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = NavyPrimaryLight,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Preview room detail",
                            modifier = Modifier.size(16.dp),
                            tint = NavyPrimaryLight,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Preview",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    OutlinedButton(
                        onClick = onEditClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, OutlineIvory),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OnSlateContainerLight,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = OnSurfaceVariantLight,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Edit",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete property",
                            tint = CancelledRed,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

private val PresetStayPhotos = listOf(
    R.drawable.stay_rooftop_pool to "Rooftop Pool",
    R.drawable.stay_lobby_reception to "Lobby",
    R.drawable.stay_room_balcony to "Balcony Room",
    R.drawable.stay_room_city_view to "City View",
    R.drawable.stay_room_wood_headboard to "Wood Suite",
    R.drawable.stay_suite_romantic to "Romantic Suite",
    R.drawable.stay_pool_loungers to "Pool Loungers",
    R.drawable.stay_restaurant to "Restaurant",
    R.drawable.stay_room_art to "Art Room",
    R.drawable.stay_national_museum to "Heritage View",
)

private val PresetCityCoordinates = listOf(
    Triple("Phnom Penh", 11.5564, 104.9282),
    Triple("Siem Reap", 13.3633, 103.8564),
    Triple("Kampot", 10.6104, 104.1817),
    Triple("Kep", 10.4833, 104.3167),
)

private val PresetAmenities = listOf(
    "Free Wi-Fi",
    "Air Conditioning",
    "Breakfast Included",
    "Rooftop Pool",
    "Free Parking",
    "Airport Pickup",
    "Work Desk",
    "Private Balcony",
    "Spa & Massage",
    "24h Check-in",
)

private val PresetCancellationPolicies = listOf(
    "24h Free Cancel" to "Free cancellation up to 24 hours before check-in. Full refund guaranteed.",
    "48h Free Cancel" to "Free cancellation up to 48 hours before check-in.",
    "Flexible 12h" to "Flexible: cancel anytime up to 12 hours before arrival.",
    "Non-refundable" to "Non-refundable booking. Date changes subject to room availability.",
)

@Composable
private fun ListingEditorDialog(
    initial: Listing?,
    defaultHostName: String = "StayEase Host",
    isSaving: Boolean = false,
    externalError: String? = null,
    onClearExternalError: () -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (Listing) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        ListingEditorContent(
            initial = initial,
            defaultHostName = defaultHostName,
            isSaving = isSaving,
            externalError = externalError,
            onClearExternalError = onClearExternalError,
            onDismiss = onDismiss,
            onSave = onSave,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListingEditorContent(
    initial: Listing?,
    defaultHostName: String = "StayEase Host",
    isSaving: Boolean = false,
    externalError: String? = null,
    onClearExternalError: () -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (Listing) -> Unit,
) {
    val context = LocalContext.current

    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var hostName by remember(initial) { mutableStateOf(initial?.hostName ?: defaultHostName) }
    var selectedType by remember(initial) { mutableStateOf(initial?.type ?: StayType.HOTEL) }
    var isAvailable by remember(initial) { mutableStateOf(initial?.isAvailable ?: true) }
    var isFeatured by remember(initial) { mutableStateOf(initial?.isFeatured ?: false) }
    var isNew by remember(initial) { mutableStateOf(initial?.isNew ?: (initial == null)) }
    var discountPercentText by remember(initial) {
        mutableStateOf((initial?.discountPercent ?: 0).takeIf { it > 0 }?.toString().orEmpty())
    }
    var description by remember(initial) {
        mutableStateOf(
            initial?.description
                ?: "Sunlit boutique room with instant booking confirmation and attentive local hospitality."
        )
    }

    var city by remember(initial) { mutableStateOf(initial?.city ?: "Phnom Penh") }
    var address by remember(initial) { mutableStateOf(initial?.address.orEmpty()) }
    var latitudeText by remember(initial) { mutableStateOf((initial?.latitude ?: 11.5564).toString()) }
    var longitudeText by remember(initial) { mutableStateOf((initial?.longitude ?: 104.9282).toString()) }

    var selectedAmenities by remember(initial) {
        mutableStateOf(
            initial?.amenities?.takeIf { it.isNotEmpty() }
                ?: listOf("Free Wi-Fi", "Air Conditioning", "Breakfast Included")
        )
    }
    var customAmenityInput by remember { mutableStateOf("") }

    var cancellationPolicy by remember(initial) {
        mutableStateOf(
            initial?.cancellationPolicy
                ?: PresetCancellationPolicies.first().second
        )
    }

    var selectedResIds by remember(initial) { mutableStateOf(initial?.photoUrls.orEmpty()) }
    var selectedUris by remember(initial) { mutableStateOf(initial?.customPhotoUris.orEmpty()) }
    var roomsList by remember(initial) {
        mutableStateOf(
            initial?.effectiveRooms?.takeIf { it.isNotEmpty() }
                ?: listOf(
                    RoomOption(
                        id = "room-${System.currentTimeMillis()}",
                        name = "Deluxe Room",
                        bedConfig = "1 King Bed",
                        maxGuests = initial?.maxGuests ?: 2,
                        sizeSqm = 30,
                        pricePerNightUsd = initial?.pricePerNightUsd ?: 45,
                        isAvailable = true,
                    )
                )
        )
    }
    var editingRoomId by remember { mutableStateOf<String?>(null) }
    var roomFormName by remember { mutableStateOf("") }
    var roomFormBed by remember { mutableStateOf("1 King Bed") }
    var roomFormPrice by remember { mutableStateOf("55") }
    var roomFormGuests by remember { mutableStateOf("2") }
    var roomFormSizeSqm by remember { mutableStateOf("32") }
    var showPresetPicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val displayedError = validationError ?: externalError
    val computedStartingPrice = roomsList.minOfOrNull { it.pricePerNightUsd } ?: 45
    val computedMaxGuests = roomsList.maxOfOrNull { it.maxGuests } ?: 2

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8),
    ) { uris ->
        if (uris.isNotEmpty()) {
            val newUriStrings = uris.map { uri ->
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                } catch (_: SecurityException) {
                    // Temporary read permission is still valid for this session
                }
                uri.toString()
            }
            selectedUris = (selectedUris + newUriStrings).distinct()
        }
    }

    val allSelectedPhotos: List<Any> = selectedResIds + selectedUris

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NavyPrimaryLight,
        unfocusedBorderColor = OutlineIvory,
        focusedLabelColor = NavyPrimaryLight,
        unfocusedLabelColor = InkSecondary,
        focusedTextColor = InkPrimary,
        unfocusedTextColor = InkPrimary,
        cursorColor = NavyPrimaryLight,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
    )

    fun clearRoomForm() {
        editingRoomId = null
        roomFormName = ""
        roomFormBed = "1 King Bed"
        roomFormPrice = "55"
        roomFormGuests = "2"
        roomFormSizeSqm = "32"
    }

    fun submitListing() {
        val cleanTitle = title.trim()
        val cleanCity = city.trim()
        val cleanAddress = address.trim().ifBlank { "$cleanCity, Cambodia" }
        val cleanHost = hostName.trim().ifBlank { defaultHostName }
        val cleanDesc = description.trim()
        val cleanPolicy = cancellationPolicy.trim().ifBlank { PresetCancellationPolicies.first().second }
        val parsedLat = latitudeText.trim().toDoubleOrNull()
        val parsedLng = longitudeText.trim().toDoubleOrNull()
        val parsedDiscount = (discountPercentText.toIntOrNull() ?: 0).coerceIn(0, 80)

        when {
            cleanTitle.isBlank() -> {
                validationError = "Please enter a room or property title."
                return
            }
            cleanCity.isBlank() -> {
                validationError = "Please enter a city."
                return
            }
            roomsList.isEmpty() -> {
                validationError = "Please add at least one room option for this property."
                return
            }
            roomsList.any { it.pricePerNightUsd <= 0 } -> {
                validationError = "All rooms must have a price greater than $0."
                return
            }
            cleanDesc.isBlank() -> {
                validationError = "Please add a property description so guests know what to expect."
                return
            }
            parsedLat == null || parsedLat !in -90.0..90.0 || parsedLng == null || parsedLng !in -180.0..180.0 -> {
                validationError = "Please enter valid map coordinates (latitude & longitude)."
                return
            }
        }

        val finalAmenities = selectedAmenities
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .ifEmpty { listOf("Free Wi-Fi") }

        val startingPrice = roomsList.minOfOrNull { it.pricePerNightUsd } ?: 45
        val highestMaxGuests = roomsList.maxOfOrNull { it.maxGuests } ?: 2

        val listing = (initial ?: Listing(
            id = "",
            title = cleanTitle,
            type = selectedType,
            city = cleanCity,
            address = cleanAddress,
            latitude = parsedLat,
            longitude = parsedLng,
            pricePerNightUsd = startingPrice,
            maxGuests = highestMaxGuests,
            rating = 4.8,
            description = cleanDesc,
            amenities = finalAmenities,
            cancellationPolicy = cleanPolicy,
            photoUrls = selectedResIds,
            customPhotoUris = selectedUris,
            isAvailable = isAvailable,
            hostName = cleanHost,
            isFeatured = isFeatured,
            isNew = isNew,
            discountPercent = parsedDiscount,
            rooms = roomsList,
        )).copy(
            title = cleanTitle,
            type = selectedType,
            city = cleanCity,
            address = cleanAddress,
            latitude = parsedLat,
            longitude = parsedLng,
            pricePerNightUsd = startingPrice,
            maxGuests = highestMaxGuests,
            description = cleanDesc,
            amenities = finalAmenities,
            cancellationPolicy = cleanPolicy,
            photoUrls = selectedResIds,
            customPhotoUris = selectedUris,
            isAvailable = isAvailable,
            hostName = cleanHost,
            isFeatured = isFeatured,
            isNew = isNew,
            discountPercent = parsedDiscount,
            rooms = roomsList,
        )
        onSave(listing)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
                Surface(color = StayNavy) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                )
                            }
                            Column {
                                Text(
                                    text = if (initial == null) "Create Room" else "Edit Room",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "All fields sync directly with Room Detail",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.78f),
                                )
                            }
                        }

                        Button(
                            onClick = { submitListing() },
                            enabled = !isSaving,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StayCoral,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier.padding(end = 8.dp),
                        ) {
                            Text(
                                text = when {
                                    isSaving -> "Saving…"
                                    initial == null -> "Publish"
                                    else -> "Save"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AnimatedVisibility(visible = displayedError != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = CancelledRedBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = CancelledRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = displayedError.orEmpty(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = CancelledRed,
                            )
                        }
                    }
                }

                // 1. Room Photos (Carousel)
                EditorSectionCard(
                    title = "Room Photos (${allSelectedPhotos.size})",
                    subtitle = "Shown in the top photo carousel on Room Detail",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = NavyContainerLight,
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "Add from gallery",
                                    tint = NavyPrimaryLight,
                                    modifier = Modifier.size(17.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add from Gallery",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimaryLight,
                                )
                            }
                        }

                        Surface(
                            onClick = { showPresetPicker = !showPresetPicker },
                            shape = RoundedCornerShape(10.dp),
                            color = if (showPresetPicker) NavyPrimaryLight else SurfaceVariantLight,
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Collections,
                                    contentDescription = "Choose preset photos",
                                    tint = if (showPresetPicker) Color.White else NavyPrimaryLight,
                                    modifier = Modifier.size(17.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showPresetPicker) "Hide Presets" else "Preset Photos",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showPresetPicker) Color.White else NavyPrimaryLight,
                                )
                            }
                        }
                    }

                    if (allSelectedPhotos.isEmpty()) {
                        Surface(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(76.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = BackgroundLight,
                            border = BorderStroke(1.dp, OutlineIvory),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = NavyPrimaryLight,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Tap to select photos for the room carousel",
                                    fontSize = 13.sp,
                                    color = InkSecondary,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(allSelectedPhotos) { index, photoModel ->
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (index == 0) 2.dp else 1.dp,
                                            color = if (index == 0) StayCoral else OutlineIvory,
                                            shape = RoundedCornerShape(12.dp),
                                        ),
                                ) {
                                    AsyncImage(
                                        model = photoModel,
                                        contentDescription = "Room photo ${index + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    if (index == 0) {
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(4.dp),
                                            shape = RoundedCornerShape(4.dp),
                                            color = StayNavy.copy(alpha = 0.9f),
                                        ) {
                                            Text(
                                                text = "Cover",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.65f))
                                            .clickable {
                                                when (photoModel) {
                                                    is Int -> selectedResIds = selectedResIds - photoModel
                                                    is String -> selectedUris = selectedUris - photoModel
                                                }
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = showPresetPicker) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Tap preset images to add or remove:",
                                fontSize = 12.sp,
                                color = InkSecondary,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PresetStayPhotos) { (resId, label) ->
                                    val isChosen = resId in selectedResIds
                                    Box(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(
                                                width = if (isChosen) 2.dp else 1.dp,
                                                color = if (isChosen) StayCoral else OutlineIvory,
                                                shape = RoundedCornerShape(10.dp),
                                            )
                                            .clickable {
                                                selectedResIds = if (isChosen) {
                                                    selectedResIds - resId
                                                } else {
                                                    selectedResIds + resId
                                                }
                                            },
                                    ) {
                                        AsyncImage(
                                            model = resId,
                                            contentDescription = label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        if (isChosen) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(StayNavy.copy(alpha = 0.45f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Room Basics (Title, Category, Host, Price, Guests, Availability)
                EditorSectionCard(
                    title = "Room Basics",
                    subtitle = "Displayed at the top and booking bar of Room Detail",
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            validationError = null
                        },
                        label = { Text("Room / Property Title") },
                        placeholder = { Text("e.g. Mekong Breeze Deluxe Suite") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        text = "Stay Category",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSecondary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StayType.entries.forEach { type ->
                            val selected = selectedType == type
                            Surface(
                                onClick = { selectedType = type },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) NavyPrimaryLight else BackgroundLight,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) NavyPrimaryLight else OutlineIvory,
                                ),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = type.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.White else InkPrimary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = hostName,
                        onValueChange = {
                            hostName = it
                            onClearExternalError()
                        },
                        label = { Text("Host / Property Group Name") },
                        placeholder = { Text("e.g. Dara Hospitality Group") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    // Live summary synced directly from Rooms below (eliminates stale duplicate price/guest fields)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = NavyContainerLight.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, OutlineIvory),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Auto-synced from ${roomsList.size} ${if (roomsList.size == 1) "room" else "rooms"}",
                                    fontSize = 11.sp,
                                    color = InkSecondary,
                                )
                                Text(
                                    text = "From $$computedStartingPrice/night · Up to $computedMaxGuests guests",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StayNavy,
                                )
                            }
                            Text(
                                text = "Edit below ↓",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StayCoralDeep,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BackgroundLight)
                            .clickable { isAvailable = !isAvailable }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Instant Booking Availability",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary,
                            )
                            Text(
                                text = if (isAvailable) "Visible and bookable by guests" else "Paused from search results",
                                fontSize = 11.sp,
                                color = InkSecondary,
                            )
                        }
                        Switch(
                            checked = isAvailable,
                            onCheckedChange = { isAvailable = it },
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

                // 2b. Home Highlights & Promotions
                EditorSectionCard(
                    title = "Home Highlights & Promotion",
                    subtitle = "Controls visibility in Home Promotions, Featured, and New sections",
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BackgroundLight)
                            .clickable { isFeatured = !isFeatured }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Featured Stay",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary,
                            )
                            Text(
                                text = "Show in Featured Stays on Home screen",
                                fontSize = 11.sp,
                                color = InkSecondary,
                            )
                        }
                        Switch(
                            checked = isFeatured,
                            onCheckedChange = { isFeatured = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = StayNavy,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = OutlineIvory,
                                uncheckedBorderColor = Color.Transparent,
                            ),
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BackgroundLight)
                            .clickable { isNew = !isNew }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "New Arrival Badge",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary,
                            )
                            Text(
                                text = "Show in New Rooms on Home screen",
                                fontSize = 11.sp,
                                color = InkSecondary,
                            )
                        }
                        Switch(
                            checked = isNew,
                            onCheckedChange = { isNew = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = StayNavy,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = OutlineIvory,
                                uncheckedBorderColor = Color.Transparent,
                            ),
                        )
                    }

                    Text(
                        text = "Promotion Discount (%)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSecondary,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(0, 10, 15, 20, 25, 30).forEach { pct ->
                            val currentPct = discountPercentText.toIntOrNull() ?: 0
                            val selected = currentPct == pct
                            Surface(
                                onClick = {
                                    discountPercentText = if (pct == 0) "" else pct.toString()
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) StayCoral else BackgroundLight,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) StayCoral else OutlineIvory,
                                ),
                            ) {
                                Text(
                                    text = if (pct == 0) "No Promo" else "-$pct% OFF",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else InkPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = discountPercentText,
                        onValueChange = { discountPercentText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Custom Discount % (0–80)") },
                        placeholder = { Text("Leave empty for no promotion") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // 3. Rooms in this Property (Multi-Room Management with Inline Edit)
                EditorSectionCard(
                    title = "Rooms in this Property (${roomsList.size})",
                    subtitle = "Tap edit on any room to adjust price/beds, or add more room types",
                ) {
                    roomsList.forEach { room ->
                        val isEditingThis = editingRoomId == room.id
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isEditingThis) CoralContainerLight.copy(alpha = 0.45f) else BackgroundLight,
                            border = BorderStroke(
                                width = if (isEditingThis) 1.5.dp else 1.dp,
                                color = if (isEditingThis) StayCoral else OutlineIvory,
                            ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = room.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary,
                                    )
                                    Text(
                                        text = "${room.bedConfig} · ${room.sizeSqm} m² · ${room.maxGuests} guests · $${room.pricePerNightUsd}/night",
                                        fontSize = 11.sp,
                                        color = InkSecondary,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            editingRoomId = room.id
                                            roomFormName = room.name
                                            roomFormBed = room.bedConfig
                                            roomFormPrice = room.pricePerNightUsd.toString()
                                            roomFormGuests = room.maxGuests.toString()
                                            roomFormSizeSqm = room.sizeSqm.toString()
                                        },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit room",
                                            tint = NavyPrimaryLight,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                    Switch(
                                        checked = room.isAvailable,
                                        onCheckedChange = { checked ->
                                            roomsList = roomsList.map {
                                                if (it.id == room.id) it.copy(isAvailable = checked) else it
                                            }
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = StayCoral,
                                            uncheckedThumbColor = Color.White,
                                            uncheckedTrackColor = OutlineIvory,
                                            uncheckedBorderColor = Color.Transparent,
                                        ),
                                    )
                                    if (roomsList.size > 1) {
                                        IconButton(
                                            onClick = {
                                                if (editingRoomId == room.id) clearRoomForm()
                                                roomsList = roomsList.filterNot { it.id == room.id }
                                            },
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove room",
                                                tint = InkSecondary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = OutlineIvory)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (editingRoomId != null) "Edit selected room" else "Add another room type",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (editingRoomId != null) StayCoralDeep else InkSecondary,
                        )
                        if (editingRoomId != null) {
                            TextButton(
                                onClick = { clearRoomForm() },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            ) {
                                Text("Cancel Edit", fontSize = 11.sp, color = InkSecondary)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = roomFormName,
                        onValueChange = { roomFormName = it },
                        label = { Text("Room Name") },
                        placeholder = { Text("e.g. Executive Suite, Twin Balcony") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = roomFormBed,
                        onValueChange = { roomFormBed = it },
                        label = { Text("Bed Setup") },
                        placeholder = { Text("e.g. 1 King Bed, 2 Queen Beds") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = roomFormPrice,
                            onValueChange = { roomFormPrice = it.filter(Char::isDigit) },
                            label = { Text("USD/Night") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = roomFormGuests,
                            onValueChange = { roomFormGuests = it.filter(Char::isDigit) },
                            label = { Text("Guests") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(0.75f),
                        )
                        OutlinedTextField(
                            value = roomFormSizeSqm,
                            onValueChange = { roomFormSizeSqm = it.filter(Char::isDigit) },
                            label = { Text("m²") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(0.7f),
                        )
                    }
                    Button(
                        onClick = {
                            val rName = roomFormName.trim()
                            val rPrice = roomFormPrice.toIntOrNull() ?: 55
                            val rGuests = (roomFormGuests.toIntOrNull() ?: 2).coerceIn(1, 12)
                            val rSize = (roomFormSizeSqm.toIntOrNull() ?: 32).coerceIn(10, 500)
                            if (rName.isNotBlank() && rPrice > 0) {
                                val targetId = editingRoomId
                                if (targetId != null) {
                                    roomsList = roomsList.map { existing ->
                                        if (existing.id == targetId) {
                                            existing.copy(
                                                name = rName,
                                                bedConfig = roomFormBed.trim().ifBlank { "1 Queen Bed" },
                                                maxGuests = rGuests,
                                                sizeSqm = rSize,
                                                pricePerNightUsd = rPrice,
                                            )
                                        } else {
                                            existing
                                        }
                                    }
                                } else {
                                    roomsList = roomsList + RoomOption(
                                        id = "room-${System.currentTimeMillis()}",
                                        name = rName,
                                        bedConfig = roomFormBed.trim().ifBlank { "1 Queen Bed" },
                                        maxGuests = rGuests,
                                        sizeSqm = rSize,
                                        pricePerNightUsd = rPrice,
                                        amenities = selectedAmenities.take(3),
                                        photoResId = selectedResIds.firstOrNull() ?: 0,
                                        photoUri = selectedUris.firstOrNull(),
                                        isAvailable = true,
                                    )
                                }
                                validationError = null
                                clearRoomForm()
                            }
                        },
                        enabled = roomFormName.isNotBlank() && (roomFormPrice.toIntOrNull() ?: 0) > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (editingRoomId != null) StayCoral else StayNavy,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = if (editingRoomId != null) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (editingRoomId != null) "Update Room" else "Add Room Type",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // 4. Description
                EditorSectionCard(
                    title = "Room Description",
                    subtitle = "Highlight the room view, bed setup, and nearby attractions",
                ) {
                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            validationError = null
                        },
                        label = { Text("Description") },
                        placeholder = { Text("Describe what makes this room comfortable and unique...") },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // 4. Amenities (Multi-select + Custom)
                EditorSectionCard(
                    title = "Amenities (${selectedAmenities.size})",
                    subtitle = "Shown as chips in the Amenities section on Room Detail",
                ) {
                    val allChipAmenities = (PresetAmenities + selectedAmenities).distinct()
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        allChipAmenities.forEach { amenity ->
                            val isSelected = amenity in selectedAmenities
                            Surface(
                                onClick = {
                                    selectedAmenities = if (isSelected) {
                                        selectedAmenities - amenity
                                    } else {
                                        selectedAmenities + amenity
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) CoralContainerLight else BackgroundLight,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) StayCoral else OutlineIvory,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = OnCoralContainerLight,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                    Text(
                                        text = amenity,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) OnCoralContainerLight else InkPrimary,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = customAmenityInput,
                            onValueChange = { customAmenityInput = it },
                            label = { Text("Custom Amenity") },
                            placeholder = { Text("e.g. River View, Free Kayaks") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                val cleaned = customAmenityInput.trim()
                                if (cleaned.isNotBlank() && cleaned !in selectedAmenities) {
                                    selectedAmenities = selectedAmenities + cleaned
                                }
                                customAmenityInput = ""
                            },
                            enabled = customAmenityInput.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyPrimaryLight,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add amenity",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                // 5. Location & Map Coordinates
                EditorSectionCard(
                    title = "Location & Map Pin",
                    subtitle = "Used for the Location card and Google Maps directions",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PresetCityCoordinates.forEach { (presetCity, presetLat, presetLng) ->
                            val isSelected = city.equals(presetCity, ignoreCase = true)
                            Surface(
                                onClick = {
                                    city = presetCity
                                    latitudeText = presetLat.toString()
                                    longitudeText = presetLng.toString()
                                    validationError = null
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) NavyContainerLight else BackgroundLight,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) NavyPrimaryLight else OutlineIvory,
                                ),
                            ) {
                                Text(
                                    text = presetCity,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) OnNavyContainerLight else InkPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = city,
                        onValueChange = {
                            city = it
                            validationError = null
                        },
                        label = { Text("City") },
                        placeholder = { Text("e.g. Siem Reap") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Street Address") },
                        placeholder = { Text("e.g. Sisowath Quay, Daun Penh, Phnom Penh") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = StayCoral,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = latitudeText,
                            onValueChange = {
                                latitudeText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == '-' }
                                validationError = null
                            },
                            label = { Text("Latitude") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = longitudeText,
                            onValueChange = {
                                longitudeText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == '-' }
                                validationError = null
                            },
                            label = { Text("Longitude") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // 6. Cancellation Policy
                EditorSectionCard(
                    title = "Cancellation Policy",
                    subtitle = "Shown on Room Detail and Booking Confirmation",
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PresetCancellationPolicies.forEach { (label, fullText) ->
                            val isSelected = cancellationPolicy.trim() == fullText
                            Surface(
                                onClick = { cancellationPolicy = fullText },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) NavyContainerLight else BackgroundLight,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) NavyPrimaryLight else OutlineIvory,
                                ),
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) OnNavyContainerLight else InkPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = cancellationPolicy,
                        onValueChange = { cancellationPolicy = it },
                        label = { Text("Policy Details") },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
}

@Composable
private fun EditorSectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineIvory),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = InkSecondary,
                )
            }
            content()
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "1. Admin - Listings Tab")
@Composable
private fun AdminPanelScreenPreview() {
    StayEaseTheme {
        AdminPanelScreen(initialTabIndex = 0)
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "2. Admin - All Bookings Tab")
@Composable
private fun AdminPanelBookingsPreview() {
    StayEaseTheme {
        AdminPanelScreen(initialTabIndex = 1)
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "3. Create Room Form")
@Composable
private fun ListingEditorDialogPreview() {
    StayEaseTheme {
        ListingEditorContent(
            initial = null,
            defaultHostName = "Sal (StayEase Admin)",
            onDismiss = {},
            onSave = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "4. Admin - Income Analytics Tab")
@Composable
private fun AdminPanelIncomePreview() {
    StayEaseTheme {
        AdminPanelScreen(initialTabIndex = 2)
    }
}
