package com.example.stayease.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stayease.R
import com.example.stayease.model.Booking
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.StayType
import com.example.stayease.notifications.StayEaseNotificationHelper
import com.example.stayease.preferences.LocalAppStrings
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.BookingCardItem
import com.example.stayease.ui.components.BookingDisplayStatus
import com.example.stayease.ui.components.FilterOptionChip
import com.example.stayease.ui.components.StayEaseScreenHeader
import com.example.stayease.ui.components.StayPhotoImage
import com.example.stayease.ui.components.toDisplayStatus
import com.example.stayease.ui.theme.AppBackground
import com.example.stayease.ui.theme.AppSurface
import com.example.stayease.ui.theme.BorderLight
import com.example.stayease.ui.theme.ForestGreen
import com.example.stayease.ui.theme.SoftSageLight
import com.example.stayease.ui.theme.StatusRejectedText
import com.example.stayease.ui.theme.StayEaseSpacing
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.TextPrimary
import com.example.stayease.ui.theme.TextSecondary
import com.example.stayease.util.StayEaseDeviceActions
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun MyTripsScreen(
    viewModel: StayEaseViewModel,
    onExploreClick: () -> Unit,
    onListingClick: (listingId: String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val bookingNotificationsEnabled by viewModel.bookingNotificationsEnabled.collectAsStateWithLifecycle()
    val context = LocalContext.current

    MyTripsContent(
        bookings = bookings,
        onCancelBooking = { booking, onResult ->
            viewModel.cancelBooking(booking.id) { result ->
                if (result.isSuccess && bookingNotificationsEnabled) {
                    StayEaseNotificationHelper.showBookingCancelledNotification(context, booking)
                }
                onResult(result)
            }
        },
        onExploreClick = onExploreClick,
        onListingClick = onListingClick,
        modifier = modifier,
    )
}

@Composable
private fun MyTripsContent(
    bookings: List<Booking>,
    onCancelBooking: (Booking, onResult: (Result<Unit>) -> Unit) -> Unit,
    onExploreClick: () -> Unit,
    onListingClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var bookingToCancel by remember { mutableStateOf<Booking?>(null) }
    var selectedStatus by rememberSaveable { mutableStateOf<BookingDisplayStatus?>(null) }
    var pendingReceiptBookingId by remember { mutableStateOf<String?>(null) }
    var viewingReceiptBooking by remember { mutableStateOf<Pair<Booking, String>?>(null) }
    var receiptRevision by remember { mutableIntStateOf(0) }

    // Zero-permission Android Photo Picker (PickVisualMedia) -> copies into app filesDir
    val receiptPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val bookingId = pendingReceiptBookingId
        pendingReceiptBookingId = null
        if (uri != null && bookingId != null) {
            coroutineScope.launch {
                val savedPath = StayEaseDeviceActions.saveLocalReceiptPhoto(
                    context = context,
                    bookingId = bookingId,
                    sourceUri = uri,
                )
                if (savedPath != null) {
                    receiptRevision += 1
                    snackbarHostState.showSnackbar("Receipt photo saved on this device.")
                } else {
                    snackbarHostState.showSnackbar("Could not save receipt photo.")
                }
            }
        }
    }

    val launchReceiptPicker: (String) -> Unit = { bookingId ->
        pendingReceiptBookingId = bookingId
        receiptPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    val filteredBookings = remember(bookings, selectedStatus) {
        if (selectedStatus == null) {
            bookings
        } else {
            bookings.filter { it.toDisplayStatus() == selectedStatus }
        }
    }

    val statusCounts = remember(bookings) {
        bookings.groupingBy { it.toDisplayStatus() }.eachCount()
    }

    bookingToCancel?.let { booking ->
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            containerColor = AppSurface,
            shape = RoundedCornerShape(20.dp),
            icon = {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = "Confirm cancellation",
                    tint = StatusRejectedText,
                    modifier = Modifier.size(28.dp),
                )
            },
            title = {
                Text(
                    text = strings.cancelBookingTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to cancel your booking at ${booking.listingTitle} (Ref: ${booking.referenceCode})? This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        bookingToCancel = null
                        onCancelBooking(booking) { result ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    if (result.isSuccess) {
                                        "Booking ${booking.referenceCode} cancelled."
                                    } else {
                                        "Could not cancel your booking. Check your connection and try again."
                                    },
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusRejectedText,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(strings.cancelBookingAction, style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) {
                    Text(strings.keepBooking, color = TextSecondary)
                }
            },
        )
    }

    viewingReceiptBooking?.let { (booking, photoPath) ->
        Dialog(onDismissRequest = { viewingReceiptBooking = null }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = AppSurface,
                border = BorderStroke(1.dp, BorderLight),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.savedReceiptTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = "${booking.listingTitle} · Ref ${booking.referenceCode}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                        }
                        IconButton(onClick = { viewingReceiptBooking = null }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close receipt preview",
                                tint = TextSecondary,
                            )
                        }
                    }

                    StayPhotoImage(
                        model = File(photoPath),
                        contentDescription = "Receipt photo for ${booking.listingTitle}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                StayEaseDeviceActions.deleteLocalReceiptPhoto(context, booking.id)
                                receiptRevision += 1
                                viewingReceiptBooking = null
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                            border = BorderStroke(1.dp, BorderLight),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedText),
                        ) {
                            Text(strings.remove, style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = {
                                viewingReceiptBooking = null
                                launchReceiptPicker(booking.id)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreen,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(strings.replace, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    val subtitle = when (bookings.size) {
        0 -> strings.trackBookingsSubtitle
        1 -> if (strings.isKhmer) "ការកក់ 1" else "1 booking"
        else -> if (strings.isKhmer) "ការកក់ ${bookings.size}" else "${bookings.size} bookings"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        topBar = {
            StayEaseScreenHeader(
                title = strings.myBookingsTitle,
                subtitle = subtitle,
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 84.dp),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Restrained Status Filter Strip (All, Pending, Confirmed, Completed, Cancelled, Rejected)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = StayEaseSpacing.screenHorizontal, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(StayEaseSpacing.sm),
            ) {
                FilterOptionChip(
                    label = if (bookings.isNotEmpty()) "${strings.all} (${bookings.size})" else strings.all,
                    selected = selectedStatus == null,
                    onClick = { selectedStatus = null },
                )
                BookingDisplayStatus.entries.forEach { status ->
                    val count = statusCounts[status] ?: 0
                    FilterOptionChip(
                        label = if (count > 0) "${status.label} ($count)" else status.label,
                        selected = selectedStatus == status,
                        onClick = {
                            selectedStatus = if (selectedStatus == status) null else status
                        },
                    )
                }
            }

            if (filteredBookings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SoftSageLight,
                            modifier = Modifier.size(72.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.EventNote,
                                    contentDescription = "No bookings",
                                    tint = ForestGreen,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                        }
                        Text(
                            text = if (selectedStatus == null) {
                                strings.noBookingsYet
                            } else {
                                "No ${selectedStatus!!.label.lowercase()} bookings"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = if (selectedStatus == null) {
                                strings.noBookingsSubtitle
                            } else {
                                "Bookings with ${selectedStatus!!.label.lowercase()} status will appear here."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                if (selectedStatus != null) {
                                    selectedStatus = null
                                } else {
                                    onExploreClick()
                                }
                            },
                            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreen,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier.height(StayEaseSpacing.buttonHeight),
                        ) {
                            Text(
                                text = if (selectedStatus != null) strings.showAllBookings else strings.exploreRooms,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = StayEaseSpacing.screenHorizontal,
                        end = StayEaseSpacing.screenHorizontal,
                        top = 4.dp,
                        bottom = 104.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(
                        items = filteredBookings,
                        key = { it.id },
                    ) { booking ->
                        val receiptPath = remember(booking.id, receiptRevision) {
                            StayEaseDeviceActions.getLocalReceiptPhotoPath(context, booking.id)
                        }
                        BookingCardItem(
                            booking = booking,
                            onCancelClick = { bookingToCancel = booking },
                            onListingClick = { onListingClick(booking.listingId) },
                            receiptPhotoPath = receiptPath,
                            onAttachReceiptClick = { launchReceiptPicker(booking.id) },
                            onViewReceiptClick = receiptPath?.let { path ->
                                { viewingReceiptBooking = booking to path }
                            },
                            onShareClick = { StayEaseDeviceActions.shareBooking(context, booking) },
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "1. My Bookings - Populated")
@Composable
private fun MyTripsPopulatedPreview() {
    val sampleBookings = listOf(
        Booking(
            id = "b1",
            referenceCode = "SE-8824PP",
            listingId = "stay-pp-1",
            listingTitle = "BKK1 Courtyard Guesthouse",
            listingCity = "Phnom Penh",
            listingPhotoUrl = R.drawable.stay_room_city_view,
            listingType = StayType.GUESTHOUSE,
            roomId = "stay-pp-2-studio",
            roomName = "Courtyard Studio Queen",
            userId = "u1",
            guestName = "Sokha Chan",
            guestEmail = "sokha@stayease.kh",
            guestPhone = "+855 12 345 678",
            checkInDate = LocalDate.now().plusDays(4),
            checkOutDate = LocalDate.now().plusDays(7),
            guestsCount = 2,
            pricePerNightUsd = 32,
            totalNights = 3,
            totalPriceUsd = 96,
            status = BookingStatus.CONFIRMED,
            createdAtLabel = "29 Dec 2026",
        ),
        Booking(
            id = "b2",
            referenceCode = "SE-4190SR",
            listingId = "stay-sr-1",
            listingTitle = "Mekong Breeze Boutique Hotel",
            listingCity = "Phnom Penh",
            listingPhotoUrl = R.drawable.stay_rooftop_pool,
            listingType = StayType.HOTEL,
            roomId = "stay-pp-1-deluxe",
            roomName = "Deluxe River View King",
            userId = "u1",
            guestName = "Sokha Chan",
            guestEmail = "sokha@stayease.kh",
            checkInDate = LocalDate.now().minusDays(10),
            checkOutDate = LocalDate.now().minusDays(7),
            guestsCount = 2,
            pricePerNightUsd = 58,
            totalNights = 3,
            totalPriceUsd = 174,
            status = BookingStatus.CONFIRMED,
            createdAtLabel = "15 Dec 2026",
        ),
        Booking(
            id = "b3",
            referenceCode = "SE-3012KP",
            listingId = "stay-kp-1",
            listingTitle = "Kampot Riverfront Guesthouse",
            listingCity = "Kampot",
            listingPhotoUrl = R.drawable.stay_room_balcony,
            listingType = StayType.GUESTHOUSE,
            roomId = "stay-kp-1-balcony",
            roomName = "Riverside Balcony Room",
            userId = "u1",
            guestName = "Sokha Chan",
            guestEmail = "sokha@stayease.kh",
            checkInDate = LocalDate.now().plusDays(14),
            checkOutDate = LocalDate.now().plusDays(16),
            guestsCount = 2,
            pricePerNightUsd = 34,
            totalNights = 2,
            totalPriceUsd = 68,
            status = BookingStatus.CANCELLED,
            createdAtLabel = "25 Dec 2026",
        ),
    )
    StayEaseTheme {
        MyTripsContent(
            bookings = sampleBookings,
            onCancelBooking = { _, _ -> },
            onExploreClick = {},
            onListingClick = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "2. My Bookings - Empty")
@Composable
private fun MyTripsEmptyPreview() {
    StayEaseTheme {
        MyTripsContent(
            bookings = emptyList(),
            onCancelBooking = { _, _ -> },
            onExploreClick = {},
            onListingClick = {},
        )
    }
}
