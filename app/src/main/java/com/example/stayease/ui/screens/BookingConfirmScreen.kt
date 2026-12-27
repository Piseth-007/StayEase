package com.example.stayease.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stayease.data.MockStayEaseRepository
import com.example.stayease.model.Booking
import com.example.stayease.model.Listing
import com.example.stayease.model.calculateNights
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.BookingStatusBadge
import com.example.stayease.ui.components.ListingPhoto
import com.example.stayease.ui.components.StayTypeBadge
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.ConfirmedGreen
import com.example.stayease.ui.theme.ConfirmedGreenBg
import com.example.stayease.ui.theme.StayCoral
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.StayNavy
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingConfirmScreen(
    listingId: String,
    checkIn: LocalDate,
    checkOut: LocalDate,
    guests: Int,
    modifier: Modifier = Modifier,
    roomId: String = "",
    roomName: String = "",
    roomPriceUsd: Int? = null,
    guestName: String = "",
    guestEmail: String = "",
    guestPhone: String = "",
    specialRequests: String = "",
    viewModel: StayEaseViewModel = viewModel(),
    onBack: () -> Unit = {},
    onViewTrips: () -> Unit = {},
    onDone: () -> Unit = onBack,
    initialConfirmedBooking: Booking? = null,
) {
    val listing = remember(listingId) { viewModel.getListingById(listingId) }
    val selectedRoom = remember(listing, roomId) {
        listing?.effectiveRooms?.firstOrNull { it.id == roomId }
            ?: listing?.availableRooms?.firstOrNull()
    }
    val effectiveRoomName = roomName.ifBlank { selectedRoom?.name ?: "Standard Room" }
    val effectivePriceUsd = roomPriceUsd ?: selectedRoom?.pricePerNightUsd ?: listing?.pricePerNightUsd ?: 0

    var isBooking by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var confirmedBooking by remember { mutableStateOf(initialConfirmedBooking) }

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = StayNavy,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                ),
                title = {
                    Text(if (confirmedBooking == null) "Confirm booking" else "Booking confirmed")
                },
                navigationIcon = {
                    // After success there is nothing to go back to; use the buttons instead.
                    if (confirmedBooking == null) {
                        IconButton(onClick = onBack, enabled = !isBooking) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (listing != null) {
                Surface(
                    color = Color.White,
                    shadowElevation = 8.dp,
                ) {
                    val booking = confirmedBooking
                    if (booking == null) {
                        ReviewBottomBar(
                            totalUsd = calculateNights(checkIn, checkOut) * effectivePriceUsd,
                            isBooking = isBooking,
                            onConfirm = {
                                if (isBooking) return@ReviewBottomBar // ignore double taps
                                isBooking = true
                                errorMessage = null
                                viewModel.createInstantBooking(
                                    listingId = listing.id,
                                    checkIn = checkIn,
                                    checkOut = checkOut,
                                    guestsCount = guests,
                                    roomId = selectedRoom?.id ?: roomId,
                                    roomName = effectiveRoomName,
                                    roomPriceUsd = effectivePriceUsd,
                                    guestName = guestName.takeIf { it.isNotBlank() },
                                    guestEmail = guestEmail.takeIf { it.isNotBlank() },
                                    guestPhone = guestPhone,
                                    specialRequests = specialRequests,
                                ) { result ->
                                    isBooking = false
                                    result
                                        .onSuccess { confirmedBooking = it }
                                        .onFailure {
                                            errorMessage = it.message ?: "Booking failed. Please try again."
                                        }
                                }
                            },
                        )
                    } else {
                        SuccessBottomBar(onViewTrips = onViewTrips, onDone = onDone)
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                listing == null -> ListingNotFound(onBack = onBack)
                confirmedBooking != null -> SuccessContent(booking = confirmedBooking!!)
                else -> ReviewContent(
                    listing = listing,
                    roomName = effectiveRoomName,
                    pricePerNightUsd = effectivePriceUsd,
                    roomMaxGuests = selectedRoom?.maxGuests ?: listing.maxGuests,
                    roomPhotoResId = selectedRoom?.photoResId?.takeIf { it != 0 } ?: listing.photoUrls.firstOrNull() ?: 0,
                    roomPhotoUri = selectedRoom?.photoUri ?: listing.customPhotoUris.firstOrNull(),
                    guestName = guestName,
                    guestEmail = guestEmail,
                    guestPhone = guestPhone,
                    specialRequests = specialRequests,
                    checkIn = checkIn,
                    checkOut = checkOut,
                    guests = guests,
                    errorMessage = errorMessage,
                )
            }
        }
    }
}

@Composable
private fun ReviewContent(
    listing: Listing,
    roomName: String,
    pricePerNightUsd: Int,
    roomMaxGuests: Int,
    roomPhotoResId: Int,
    roomPhotoUri: String?,
    guestName: String,
    guestEmail: String,
    guestPhone: String,
    specialRequests: String,
    checkIn: LocalDate,
    checkOut: LocalDate,
    guests: Int,
    errorMessage: String?,
) {
    val nights = calculateNights(checkIn, checkOut)
    val total = nights * pricePerNightUsd

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Listing & Selected Room summary
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ListingPhoto(
                    photoResId = roomPhotoResId,
                    photoUri = roomPhotoUri,
                    title = roomName,
                    stayType = listing.type,
                    modifier = Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)),
                )
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    StayTypeBadge(type = listing.type)
                    Spacer(Modifier.height(6.dp))
                    Text(listing.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        roomName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = StayCoral,
                    )
                    Text(
                        listing.city,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Guest Details card
        if (guestName.isNotBlank() || guestEmail.isNotBlank() || guestPhone.isNotBlank()) {
            SectionCard(title = "Guest details") {
                if (guestName.isNotBlank()) DetailRow("Full name", guestName)
                if (guestEmail.isNotBlank()) DetailRow("Email", guestEmail)
                if (guestPhone.isNotBlank()) DetailRow("Phone", guestPhone)
                if (specialRequests.isNotBlank()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = specialRequests,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Trip details
        SectionCard(title = "Your trip") {
            DetailRow("Room", roomName)
            DetailRow("Check-in", checkIn.format(DateFormat))
            DetailRow("Check-out", checkOut.format(DateFormat))
            DetailRow("Nights", nights.toString())
            DetailRow("Guests", "$guests (max $roomMaxGuests)")
        }

        // Price breakdown
        SectionCard(title = "Price details") {
            DetailRow("$$pricePerNightUsd x $nights night${if (nights > 1) "s" else ""}", "$$total")
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            DetailRow("Total (USD)", "$$total", emphasize = true)
        }

        SectionCard(title = "Cancellation policy") {
            Text(
                listing.cancellationPolicy,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (errorMessage != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewBottomBar(totalUsd: Int, isBooking: Boolean, onConfirm: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text("Total", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$$totalUsd", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
        Button(
            onClick = onConfirm,
            enabled = !isBooking,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = StayCoral,
                contentColor = Color.White,
            ),
            modifier = Modifier.height(50.dp),
        ) {
            if (isBooking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color.White,
                )
            } else {
                Text("Confirm booking", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SuccessContent(booking: Booking) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Surface(shape = RoundedCornerShape(999.dp), color = ConfirmedGreenBg) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = ConfirmedGreen,
                modifier = Modifier.padding(16.dp).size(56.dp),
            )
        }
        Text("You're all set!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "A confirmation was sent to ${booking.guestEmail}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        SectionCard(title = "Reference") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(booking.referenceCode, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                BookingStatusBadge(status = booking.status)
            }
        }

        SectionCard(title = booking.listingTitle) {
            if (booking.roomName.isNotBlank()) {
                DetailRow("Room", booking.roomName)
            }
            DetailRow("Guest", booking.guestName)
            if (booking.guestPhone.isNotBlank()) {
                DetailRow("Phone", booking.guestPhone)
            }
            DetailRow("City", booking.listingCity)
            DetailRow("Check-in", booking.checkInDate.format(DateFormat))
            DetailRow("Check-out", booking.checkOutDate.format(DateFormat))
            DetailRow("Guests", booking.guestsCount.toString())
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            DetailRow("Total paid (USD)", "$${booking.totalPriceUsd}", emphasize = true)
        }
    }
}

@Composable
private fun SuccessBottomBar(onViewTrips: () -> Unit, onDone: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = onDone,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(50.dp),
        ) { Text("Done") }
        Button(
            onClick = onViewTrips,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(50.dp),
        ) { Text("View my trips", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun ListingNotFound(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Default.ErrorOutline, contentDescription = null, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text("We couldn't find this stay.", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBack) { Text("Go back") }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, emphasize: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (emphasize) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Normal,
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasize) FontWeight.ExtraBold else FontWeight.SemiBold,
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "1. Review Booking")
@Composable
private fun BookingConfirmReviewPreview() {
    val sampleListing = MockStayEaseRepository.sampleListings().first()
    val sampleRoom = sampleListing.effectiveRooms.first()
    StayEaseTheme {
        BookingConfirmScreen(
            listingId = sampleListing.id,
            roomId = sampleRoom.id,
            roomName = sampleRoom.name,
            roomPriceUsd = sampleRoom.pricePerNightUsd,
            guestName = "Sokha Chan",
            guestEmail = "sokha@stayease.kh",
            guestPhone = "+855 12 345 678",
            specialRequests = "Arrival: 14:00 – 16:00 · Nationality: Cambodia",
            checkIn = LocalDate.now().plusDays(2),
            checkOut = LocalDate.now().plusDays(4),
            guests = 2,
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "2. Booking Confirmed")
@Composable
private fun BookingConfirmSuccessPreview() {
    val sampleBooking = MockStayEaseRepository.sampleBookings().first()
    StayEaseTheme {
        BookingConfirmScreen(
            listingId = sampleBooking.listingId,
            checkIn = sampleBooking.checkInDate,
            checkOut = sampleBooking.checkOutDate,
            guests = sampleBooking.guestsCount,
            initialConfirmedBooking = sampleBooking,
        )
    }
}