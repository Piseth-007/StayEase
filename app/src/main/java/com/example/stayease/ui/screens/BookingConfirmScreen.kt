package com.example.stayease.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stayease.data.MockStayEaseRepository
import com.example.stayease.model.Booking
import com.example.stayease.model.Listing
import com.example.stayease.model.calculateNights
import com.example.stayease.notifications.StayEaseNotificationHelper
import com.example.stayease.preferences.LocalAppCurrency
import com.example.stayease.preferences.LocalAppStrings
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.util.StayEaseDeviceActions
import com.example.stayease.ui.components.BookingDisplayStatusBadge
import com.example.stayease.ui.components.ListingPhoto
import com.example.stayease.ui.components.StayEaseScreenHeader
import com.example.stayease.ui.components.StayTypeBadge
import com.example.stayease.ui.components.toDisplayStatus
import com.example.stayease.ui.theme.AppBackground
import com.example.stayease.ui.theme.AppSurface
import com.example.stayease.ui.theme.AppSurfaceSubtle
import com.example.stayease.ui.theme.BorderLight
import com.example.stayease.ui.theme.DividerLight
import com.example.stayease.ui.theme.ForestGreen
import com.example.stayease.ui.theme.StatusConfirmedBg
import com.example.stayease.ui.theme.StatusConfirmedText
import com.example.stayease.ui.theme.StatusRejectedBg
import com.example.stayease.ui.theme.StatusRejectedText
import com.example.stayease.ui.theme.StayEaseSpacing
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.TextPrimary
import com.example.stayease.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.US)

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
    val context = LocalContext.current
    val bookingNotificationsEnabled by viewModel.bookingNotificationsEnabled.collectAsStateWithLifecycle()
    val listing = remember(listingId) { viewModel.getListingById(listingId) }
    val selectedRoom = remember(listing, roomId) {
        listing?.effectiveRooms?.firstOrNull { it.id == roomId }
            ?: listing?.availableRooms?.firstOrNull()
    }
    val effectiveRoomName = roomName.ifBlank { selectedRoom?.name ?: "Standard Room" }
    val effectivePriceUsd = roomPriceUsd ?: selectedRoom?.pricePerNightUsd ?: listing?.pricePerNightUsd ?: 0

    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    // Never set to confirmed until backend (Firestore/repository) returns Result.success(booking)
    var confirmedBooking by remember { mutableStateOf(initialConfirmedBooking) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        topBar = {
            StayEaseScreenHeader(
                title = if (confirmedBooking == null) "Review Booking" else "Booking Confirmed",
                subtitle = if (confirmedBooking == null) "Step 3 of 3" else "Reference ${confirmedBooking?.referenceCode.orEmpty()}",
                onBackClick = if (confirmedBooking == null) onBack else null,
            )
        },
        bottomBar = {
            if (listing != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = AppSurface,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = BorderLight, thickness = 1.dp)
                        Box(modifier = Modifier.navigationBarsPadding()) {
                            val current = confirmedBooking
                            if (current == null) {
                                ReviewBottomBar(
                                    totalUsd = calculateNights(checkIn, checkOut) * effectivePriceUsd,
                                    isSubmitting = isSubmitting,
                                    onConfirm = {
                                        isSubmitting = true
                                        errorMessage = null
                                        viewModel.createInstantBooking(
                                            listingId = listing.id,
                                            checkIn = checkIn,
                                            checkOut = checkOut,
                                            guestsCount = guests,
                                            roomId = selectedRoom?.id ?: roomId,
                                            roomName = effectiveRoomName,
                                            roomPriceUsd = effectivePriceUsd,
                                            guestName = guestName.ifBlank { null },
                                            guestEmail = guestEmail.ifBlank { null },
                                            guestPhone = guestPhone,
                                            specialRequests = specialRequests,
                                        ) { result ->
                                            isSubmitting = false
                                            result
                                                .onSuccess { booking ->
                                                    confirmedBooking = booking
                                                    if (bookingNotificationsEnabled) {
                                                        StayEaseNotificationHelper.showBookingConfirmedNotification(
                                                            context = context,
                                                            booking = booking,
                                                        )
                                                    }
                                                }
                                                .onFailure {
                                                    errorMessage = it.message
                                                        ?: "Could not complete your booking request. Please try again."
                                                }
                                        }
                                    },
                                )
                            } else {
                                SuccessBottomBar(onViewTrips = onViewTrips, onDone = onDone)
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                listing == null -> ListingNotFound(onBack = onBack)
                confirmedBooking != null -> ConfirmedBody(
                    booking = confirmedBooking!!,
                    onShareBooking = { StayEaseDeviceActions.shareBooking(context, confirmedBooking!!) },
                )
                else -> ReviewBody(
                    listing = listing,
                    roomName = effectiveRoomName,
                    roomPhotoResId = selectedRoom?.photoResId?.takeIf { it != 0 }
                        ?: listing.photoUrls.firstOrNull() ?: 0,
                    roomPhotoUri = selectedRoom?.photoUri ?: listing.customPhotoUris.firstOrNull(),
                    pricePerNightUsd = effectivePriceUsd,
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
private fun ReviewBody(
    listing: Listing,
    roomName: String,
    roomPhotoResId: Int,
    roomPhotoUri: String?,
    pricePerNightUsd: Int,
    guestName: String,
    guestEmail: String,
    guestPhone: String,
    specialRequests: String,
    checkIn: LocalDate,
    checkOut: LocalDate,
    guests: Int,
    errorMessage: String?,
) {
    val currency = LocalAppCurrency.current
    val strings = LocalAppStrings.current
    val nights = calculateNights(checkIn, checkOut)
    val roomSubtotal = nights * pricePerNightUsd
    val totalUsd = roomSubtotal

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(StayEaseSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BookingStepIndicator(currentStep = 3)

        // 1. Selected Property Summary
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
            color = AppSurface,
            border = BorderStroke(1.dp, BorderLight),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(StayEaseSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ListingPhoto(
                    photoResId = roomPhotoResId,
                    photoUri = roomPhotoUri,
                    title = listing.title,
                    stayType = listing.type,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    StayTypeBadge(type = listing.type)
                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = roomName,
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestGreen,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = listing.address.ifBlank { listing.city },
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                    )
                }
            }
        }

        // 2. Stay Dates & Duration
        SectionBlock(title = "Rental details") {
            DetailRow("Check-in", checkIn.format(DateFormat))
            DetailRow("Check-out", checkOut.format(DateFormat))
            DetailRow("Duration", "$nights ${if (nights == 1) "night" else "nights"}")
            DetailRow("Guests", "$guests ${if (guests == 1) "guest" else "guests"}")
        }

        // 3. Tenant / Guest Details
        if (guestName.isNotBlank() || guestEmail.isNotBlank() || guestPhone.isNotBlank()) {
            SectionBlock(title = "Tenant details") {
                if (guestName.isNotBlank()) DetailRow("Full name", guestName)
                if (guestEmail.isNotBlank()) DetailRow("Email", guestEmail)
                if (guestPhone.isNotBlank()) DetailRow("Phone", guestPhone)
                if (specialRequests.isNotBlank()) {
                    HorizontalDivider(
                        color = DividerLight,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                    Text(
                        text = "Notes",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = specialRequests,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                }
            }
        }

        // 4. Transparent Price Breakdown
        SectionBlock(title = "Price breakdown") {
            DetailRow("Room rate (${currency.formatNightly(pricePerNightUsd)} × ${strings.nightsText(nights)})", currency.formatTotal(roomSubtotal))
            DetailRow("Service & booking fee", "${currency.formatNightly(0)} (Included)")
            DetailRow("Taxes & local charges", "Included")
            HorizontalDivider(
                color = DividerLight,
                modifier = Modifier.padding(vertical = 10.dp),
            )
            DetailRow("Total due", currency.formatTotal(totalUsd), emphasize = true)
        }

        // 5. Rental Conditions
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
            color = AppSurfaceSubtle,
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(18.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Cancellation & booking terms",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = listing.cancellationPolicy.ifBlank {
                            "Standard booking terms apply. Availability is verified on submission."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        // Error Banner (e.g., overlap conflict or sign-in required)
        if (errorMessage != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                color = StatusRejectedBg,
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = StatusRejectedText,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = StatusRejectedText,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ReviewBottomBar(
    totalUsd: Int,
    isSubmitting: Boolean,
    onConfirm: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StayEaseSpacing.screenHorizontal, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Button(
            onClick = onConfirm,
            enabled = !isSubmitting,
            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen,
                contentColor = Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = LocalAppStrings.current.confirmingAvailability,
                    style = MaterialTheme.typography.labelLarge,
                )
            } else {
                Text(
                    text = "${LocalAppStrings.current.confirmBooking} · ${LocalAppCurrency.current.formatTotal(totalUsd)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun ConfirmedBody(
    booking: Booking,
    onShareBooking: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(StayEaseSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Honest Backend-Verified Confirmation Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
            color = StatusConfirmedBg,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = AppSurface,
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Booking confirmed",
                            tint = StatusConfirmedText,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                Text(
                    text = "Your booking is confirmed",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Confirmation reference",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
                Text(
                    text = booking.referenceCode,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ForestGreen,
                )
                BookingDisplayStatusBadge(status = booking.toDisplayStatus())
            }
        }

        SectionBlock(title = booking.listingTitle) {
            if (booking.roomName.isNotBlank()) DetailRow("Room", booking.roomName)
            DetailRow("Tenant", booking.guestName)
            if (booking.guestPhone.isNotBlank()) DetailRow("Phone", booking.guestPhone)
            DetailRow("City", booking.listingCity)
            DetailRow("Check-in", booking.checkInDate.format(DateFormat))
            DetailRow("Check-out", booking.checkOutDate.format(DateFormat))
            DetailRow("Guests", booking.guestsCount.toString())
            HorizontalDivider(
                color = DividerLight,
                modifier = Modifier.padding(vertical = 10.dp),
            )
            DetailRow(LocalAppStrings.current.totalAmount, LocalAppCurrency.current.formatTotal(booking.totalPriceUsd), emphasize = true)
        }

        OutlinedButton(
            onClick = onShareBooking,
            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
            border = BorderStroke(1.dp, BorderLight),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(StayEaseSpacing.buttonHeight),
        ) {
            Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = LocalAppStrings.current.shareBookingDetails,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = LocalAppStrings.current.shareBookingDetails,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun SuccessBottomBar(onViewTrips: () -> Unit, onDone: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StayEaseSpacing.screenHorizontal, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = onDone,
            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
            border = BorderStroke(1.dp, BorderLight),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            modifier = Modifier
                .weight(1f)
                .height(StayEaseSpacing.buttonHeight),
        ) {
            Text("Home", style = MaterialTheme.typography.labelLarge)
        }
        Button(
            onClick = onViewTrips,
            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen,
                contentColor = Color.White,
            ),
            modifier = Modifier
                .weight(1f)
                .height(StayEaseSpacing.buttonHeight),
        ) {
            Text(
                text = "My Bookings",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ListingNotFound(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "We couldn't find this property.",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onBack,
            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        ) {
            Text("Go back", color = Color.White)
        }
    }
}

@Composable
private fun SectionBlock(title: String, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
        color = AppSurface,
        border = BorderStroke(1.dp, BorderLight),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(StayEaseSpacing.md),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, emphasize: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color = if (emphasize) TextPrimary else TextSecondary,
        )
        Text(
            text = value,
            style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Medium,
            color = if (emphasize) ForestGreen else TextPrimary,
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
