package com.example.stayease.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Pool
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.stayease.R
import com.example.stayease.data.MockStayEaseRepository
import com.example.stayease.model.Listing
import com.example.stayease.model.Review
import com.example.stayease.model.RoomOption
import com.example.stayease.model.calculateNights
import com.example.stayease.preferences.LocalAppCurrency
import com.example.stayease.preferences.LocalAppStrings
import com.example.stayease.ui.components.AppDatePickerDialog
import com.example.stayease.ui.components.StayPhotoImage
import com.example.stayease.ui.components.StayTypeBadge
import com.example.stayease.ui.theme.AppBackground
import com.example.stayease.ui.theme.AppSurface
import com.example.stayease.ui.theme.AppSurfaceSubtle
import com.example.stayease.ui.theme.BorderLight
import com.example.stayease.ui.theme.DividerLight
import com.example.stayease.ui.theme.ForestGreen
import com.example.stayease.ui.theme.OnSoftSage
import com.example.stayease.ui.theme.SoftSage
import com.example.stayease.ui.theme.SoftSageLight
import com.example.stayease.ui.theme.StatusCancelledBg
import com.example.stayease.ui.theme.StatusCancelledText
import com.example.stayease.ui.theme.StatusConfirmedBg
import com.example.stayease.ui.theme.StatusConfirmedText
import com.example.stayease.ui.theme.StayEaseSpacing
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.TextPrimary
import com.example.stayease.ui.theme.TextSecondary
import com.example.stayease.ui.theme.WarmOrange
import com.example.stayease.ui.theme.WarmOrangeDeep
import com.example.stayease.util.StayEaseDeviceActions
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListingDetailScreen(
    listing: Listing,
    modifier: Modifier = Modifier,
    checkInDate: LocalDate = LocalDate.now().plusDays(2),
    checkOutDate: LocalDate = LocalDate.now().plusDays(4),
    guestsCount: Int = 2,
    isSaved: Boolean = false,
    bookedRoomIds: Set<String> = emptySet(),
    onToggleSave: (() -> Unit)? = null,
    onCheckInDateChanged: (LocalDate) -> Unit = {},
    onCheckOutDateChanged: (LocalDate) -> Unit = {},
    onIncrementGuests: () -> Unit = {},
    onDecrementGuests: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onAddReview: (stars: Int, comment: String, onResult: (Result<Review>) -> Unit) -> Unit = { _, _, _ -> },
    onSelectRoom: (room: RoomOption, hostQuestion: String) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val currency = LocalAppCurrency.current
    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var hostQuestion by rememberSaveable(listing.id) { mutableStateOf("") }
    var showWriteReviewDialog by rememberSaveable { mutableStateOf(false) }
    var showContactHostDialog by rememberSaveable { mutableStateOf(false) }
    var showCheckInPicker by remember { mutableStateOf(false) }
    var showCheckOutPicker by remember { mutableStateOf(false) }

    val rooms = remember(listing) { listing.effectiveRooms }
    val availableRooms = remember(rooms, listing.isAvailable, bookedRoomIds, guestsCount) {
        if (!listing.isAvailable) emptyList()
        else rooms.filter { it.isAvailable && it.id !in bookedRoomIds && it.maxGuests >= guestsCount }
    }
    var selectedRoomId by remember(listing.id, bookedRoomIds) {
        mutableStateOf(availableRooms.firstOrNull()?.id)
    }
    val selectedRoom = availableRooms.firstOrNull { it.id == selectedRoomId }
        ?: availableRooms.firstOrNull()

    val averageRating = if (listing.reviews.isNotEmpty()) {
        listing.reviews.map { it.rating }.average()
    } else {
        listing.rating
    }
    val formattedRating = String.format(Locale.US, "%.1f", averageRating)
    val nights = calculateNights(checkInDate, checkOutDate)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AppSurface,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = BorderLight, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = StayEaseSpacing.screenHorizontal, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            if (selectedRoom != null) {
                                Text(
                                    text = selectedRoom.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = currency.formatNightly(selectedRoom?.pricePerNightUsd ?: listing.pricePerNightUsd),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = strings.perNight,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(bottom = 4.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Button(
                            onClick = { selectedRoom?.let { onSelectRoom(it, hostQuestion) } },
                            enabled = selectedRoom != null,
                            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreen,
                                contentColor = Color.White,
                                disabledContainerColor = BorderLight,
                                disabledContentColor = TextSecondary,
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            modifier = Modifier.height(StayEaseSpacing.buttonHeight),
                        ) {
                            Text(
                                text = if (selectedRoom != null) strings.bookRoom else strings.unavailable,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
        ) {
            // 1. Large Edge-to-Edge Image Gallery with Clean Floating Controls
            val photos = listing.allPhotos
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(312.dp)
                    .background(AppSurfaceSubtle),
            ) {
                if (photos.isNotEmpty()) {
                    val pagerState = rememberPagerState(pageCount = { photos.size })
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        StayPhotoImage(
                            model = photos[page],
                            contentDescription = "${listing.title} photo ${page + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    if (photos.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            repeat(photos.size) { index ->
                                val isSelected = pagerState.currentPage == index
                                val dotWidth by animateDpAsState(
                                    targetValue = if (isSelected) 18.dp else 6.dp,
                                    label = "galleryDotWidth",
                                )
                                Box(
                                    modifier = Modifier
                                        .height(6.dp)
                                        .width(dotWidth)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) Color.White else Color.White.copy(alpha = 0.5f)
                                        )
                                        .clickable {
                                            coroutineScope.launch {
                                                pagerState.animateScrollToPage(index)
                                            }
                                        },
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 16.dp, bottom = 12.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.55f),
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1} / ${photos.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            contentDescription = listing.title,
                            tint = ForestGreen,
                            modifier = Modifier.size(56.dp),
                        )
                    }
                }

                // Floating Back & Favorite Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = AppSurface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { StayEaseDeviceActions.shareListing(context, listing) },
                            shape = CircleShape,
                            color = AppSurface.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.size(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Share property",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }

                        if (onToggleSave != null) {
                            Surface(
                                onClick = onToggleSave,
                                shape = CircleShape,
                                color = AppSurface.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, BorderLight),
                                modifier = Modifier.size(42.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = if (isSaved) "Remove from favorites" else "Save property",
                                        tint = if (isSaved) WarmOrange else TextPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Main Editorial Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = StayEaseSpacing.screenHorizontal, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(StayEaseSpacing.sectionGap),
            ) {
                // Header: Category, Rating, Title, Address, Availability summary
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StayTypeBadge(type = listing.type)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Rating",
                                tint = WarmOrange,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = formattedRating,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                            )
                            if (listing.reviews.isNotEmpty()) {
                                Text(
                                    text = "(${listing.reviews.size})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }

                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(17.dp),
                        )
                        Text(
                            text = listing.address.ifBlank { listing.city },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }

                    // Availability status line
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (availableRooms.isNotEmpty()) StatusConfirmedBg else StatusCancelledBg,
                        ) {
                            Text(
                                text = when {
                                    availableRooms.isNotEmpty() ->
                                        "${availableRooms.size} of ${rooms.size} room types available"
                                    rooms.none { it.maxGuests >= guestsCount } ->
                                        "No room fits $guestsCount guests"
                                    else -> "Currently unavailable for these dates"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (availableRooms.isNotEmpty()) StatusConfirmedText else StatusCancelledText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Text(
                            text = "Up to ${listing.maxGuests} guests",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }

                HorizontalDivider(color = DividerLight)

                // Description
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "About this property",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = listing.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary.copy(alpha = 0.88f),
                    )
                }

                // Dates & Guests Control
                TripDatesAndGuestsCard(
                    checkInDate = checkInDate,
                    checkOutDate = checkOutDate,
                    nights = nights,
                    guestsCount = guestsCount,
                    onCheckInClick = { showCheckInPicker = true },
                    onCheckOutClick = { showCheckOutPicker = true },
                    onIncrementGuests = onIncrementGuests,
                    onDecrementGuests = onDecrementGuests,
                )

                // Room Options Section
                AvailableRoomsSection(
                    rooms = rooms,
                    propertyAvailable = listing.isAvailable,
                    bookedRoomIds = bookedRoomIds,
                    guestsCount = guestsCount,
                    selectedRoomId = selectedRoom?.id,
                    onHighlightRoom = { room -> selectedRoomId = room.id },
                    onChooseRoom = { room ->
                        selectedRoomId = room.id
                        onSelectRoom(room, hostQuestion)
                    },
                )

                HorizontalDivider(color = DividerLight)

                // Facilities & Amenities (Clean FlowRow)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Facilities & amenities",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listing.amenities.forEach { amenity ->
                            AmenityChip(amenity)
                        }
                    }
                }

                HorizontalDivider(color = DividerLight)

                // Landlord / Host Section + Contact Landlord Action
                LandlordInfoSection(
                    hostName = listing.hostName,
                    city = listing.city,
                    onContactClick = { showContactHostDialog = true },
                )

                HorizontalDivider(color = DividerLight)

                // Location Section
                ListingLocationSection(
                    listing = listing,
                    onOpenMaps = {
                        val uri = Uri.parse(
                            "geo:${listing.latitude},${listing.longitude}?q=${listing.latitude},${listing.longitude}(${Uri.encode(listing.title)})"
                        )
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        runCatching { context.startActivity(intent) }
                    },
                )

                HorizontalDivider(color = DividerLight)

                // Rental Conditions & Cancellation Policy
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Rental conditions",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp),
                        )
                        Text(
                            text = listing.cancellationPolicy.ifBlank {
                                "Standard booking & cancellation terms apply."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                }

                HorizontalDivider(color = DividerLight)

                // Reviews Section
                ListingReviewsSection(
                    formattedRating = formattedRating,
                    averageRating = averageRating,
                    reviews = listing.reviews,
                    onWriteReviewClick = { showWriteReviewDialog = true },
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showCheckInPicker) {
        AppDatePickerDialog(
            initialDate = checkInDate,
            onDateSelected = onCheckInDateChanged,
            onDismiss = { showCheckInPicker = false },
        )
    }

    if (showCheckOutPicker) {
        AppDatePickerDialog(
            initialDate = checkOutDate,
            minDate = checkInDate.plusDays(1),
            onDateSelected = onCheckOutDateChanged,
            onDismiss = { showCheckOutPicker = false },
        )
    }

    if (showContactHostDialog) {
        ContactLandlordDialog(
            hostName = listing.hostName,
            propertyTitle = listing.title,
            onDismiss = { showContactHostDialog = false },
            onSendInquiry = { question ->
                hostQuestion = question
                showContactHostDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Question saved. ${listing.hostName} will see it with your booking.")
                }
            },
        )
    }

    if (showWriteReviewDialog) {
        WriteReviewDialog(
            listingTitle = listing.title,
            onDismiss = { showWriteReviewDialog = false },
            onSubmit = { stars, comment ->
                showWriteReviewDialog = false
                onAddReview(stars, comment) { result ->
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            result.fold(
                                onSuccess = { "Thanks! Your review is posted." },
                                onFailure = { it.message ?: "Could not post your review. Please try again." },
                            ),
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun LandlordInfoSection(
    hostName: String,
    city: String,
    onContactClick: () -> Unit,
) {
    val initials = remember(hostName) {
        hostName.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "H" }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Property host",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    shape = CircleShape,
                    color = SoftSage,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleSmall,
                            color = ForestGreen,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = hostName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Host in $city",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            OutlinedButton(
                onClick = onContactClick,
                shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                border = BorderStroke(1.dp, BorderLight),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = AppSurface,
                    contentColor = ForestGreen,
                ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Contact", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ContactLandlordDialog(
    hostName: String,
    propertyTitle: String,
    onDismiss: () -> Unit,
    onSendInquiry: (String) -> Unit,
) {
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Contact $hostName",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Your question about $propertyTitle is added to your booking notes, so the host sees it when you book.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    placeholder = {
                        Text(
                            "Write your question...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = BorderLight,
                        cursorColor = ForestGreen,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSendInquiry(message.trim()) },
                enabled = message.isNotBlank(),
                shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White,
                ),
            ) {
                Text("Add to booking", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
    )
}

@Composable
private fun ListingLocationSection(
    listing: Listing,
    onOpenMaps: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Location",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
            color = AppSurface,
            border = BorderStroke(1.dp, BorderLight),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Clean Map Preview Tile
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .background(SoftSageLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(BorderLight),
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(BorderLight),
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = ForestGreen,
                            border = BorderStroke(2.dp, AppSurface),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AppSurface,
                            border = BorderStroke(1.dp, BorderLight),
                        ) {
                            Text(
                                text = "${listing.city}, Cambodia",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = listing.address.ifBlank { listing.city },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "%.4f° N, %.4f° E",
                                listing.latitude,
                                listing.longitude,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    OutlinedButton(
                        onClick = onOpenMaps,
                        shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                        border = BorderStroke(1.dp, BorderLight),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestGreen),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Directions,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Directions", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ListingReviewsSection(
    formattedRating: String,
    averageRating: Double,
    reviews: List<Review>,
    onWriteReviewClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Reviews & rating",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            TextButton(onClick = onWriteReviewClick) {
                Icon(
                    imageVector = Icons.Outlined.RateReview,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Write review",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestGreen,
                )
            }
        }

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = formattedRating,
                        style = MaterialTheme.typography.headlineLarge,
                        color = ForestGreen,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(5) { index ->
                            Icon(
                                imageVector = if (index < averageRating.toInt()) {
                                    Icons.Filled.Star
                                } else {
                                    Icons.Outlined.StarOutline
                                },
                                contentDescription = null,
                                tint = WarmOrange,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    Text(
                        text = if (reviews.size == 1) "1 review" else "${reviews.size} reviews",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(64.dp)
                        .background(DividerLight),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RatingCategoryBar("Cleanliness", (averageRating / 5.0).toFloat().coerceIn(0f, 1f))
                    RatingCategoryBar("Location", ((averageRating + 0.1) / 5.0).toFloat().coerceIn(0f, 1f))
                    RatingCategoryBar("Value", ((averageRating - 0.1) / 5.0).toFloat().coerceIn(0f, 1f))
                }
            }
        }

        if (reviews.isEmpty()) {
            Text(
                text = "No reviews yet. Be the first guest to share feedback.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        } else {
            reviews.forEachIndexed { idx, review ->
                ReviewItemRow(review = review)
                if (idx < reviews.lastIndex) {
                    HorizontalDivider(color = DividerLight)
                }
            }
        }
    }
}

@Composable
private fun RatingCategoryBar(label: String, progress: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            modifier = Modifier.width(72.dp),
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = ForestGreen,
            trackColor = SoftSage,
        )
    }
}

@Composable
private fun ReviewItemRow(review: Review) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = SoftSageLight,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = review.authorName.take(1).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestGreen,
                        )
                    }
                }
                Column {
                    Text(
                        text = review.authorName,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                    )
                    if (review.dateLabel.isNotBlank()) {
                        Text(
                            text = review.dateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = WarmOrange,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = String.format(Locale.US, "%.1f", review.rating),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )
            }
        }

        Text(
            text = review.comment,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary.copy(alpha = 0.88f),
        )
    }
}

@Composable
private fun WriteReviewDialog(
    listingTitle: String,
    onDismiss: () -> Unit,
    onSubmit: (stars: Int, comment: String) -> Unit,
) {
    var selectedStars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Review $listingTitle",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { selectedStars = star }) {
                            Icon(
                                imageVector = if (star <= selectedStars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = "$star stars",
                                tint = if (star <= selectedStars) WarmOrange else BorderLight,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    placeholder = {
                        Text(
                            "Share what you liked about the room and location...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = BorderLight,
                        cursorColor = ForestGreen,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedStars, comment) },
                enabled = comment.isNotBlank(),
                shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White,
                ),
            ) {
                Text("Submit", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
    )
}

@Composable
private fun AmenityChip(amenity: String) {
    val icon = remember(amenity) {
        val lower = amenity.lowercase()
        when {
            "wi-fi" in lower || "wifi" in lower -> Icons.Outlined.Wifi
            "air" in lower || "ac" in lower -> Icons.Outlined.AcUnit
            "pool" in lower -> Icons.Outlined.Pool
            "parking" in lower -> Icons.Outlined.LocalParking
            "breakfast" in lower || "cafe" in lower || "dining" in lower -> Icons.Outlined.Restaurant
            else -> Icons.Outlined.CheckCircle
        }
    }

    Surface(
        shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
        color = AppSurface,
        border = BorderStroke(1.dp, BorderLight),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ForestGreen,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = amenity,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
            )
        }
    }
}

@Composable
private fun TripDatesAndGuestsCard(
    checkInDate: LocalDate,
    checkOutDate: LocalDate,
    nights: Int,
    guestsCount: Int,
    onCheckInClick: () -> Unit,
    onCheckOutClick: () -> Unit,
    onIncrementGuests: () -> Unit,
    onDecrementGuests: () -> Unit,
) {
    val fmt = remember { DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Stay dates & guests",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                )
                Text(
                    text = "$nights ${if (nights == 1) "night" else "nights"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ForestGreen,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    onClick = onCheckInClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                    color = AppSurfaceSubtle,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(13.dp),
                            )
                            Text("Check-in", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Text(
                            text = checkInDate.format(fmt),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                        )
                    }
                }

                Surface(
                    onClick = onCheckOutClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                    color = AppSurfaceSubtle,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(13.dp),
                            )
                            Text("Check-out", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Text(
                            text = checkOutDate.format(fmt),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PeopleOutline,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "$guestsCount ${if (guestsCount == 1) "guest" else "guests"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = onDecrementGuests,
                        shape = CircleShape,
                        color = AppSurfaceSubtle,
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Remove,
                                contentDescription = "Decrease guests",
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Surface(
                        onClick = onIncrementGuests,
                        shape = CircleShape,
                        color = AppSurfaceSubtle,
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Increase guests",
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AvailableRoomsSection(
    rooms: List<RoomOption>,
    propertyAvailable: Boolean,
    bookedRoomIds: Set<String>,
    guestsCount: Int,
    selectedRoomId: String?,
    onHighlightRoom: (RoomOption) -> Unit,
    onChooseRoom: (RoomOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Choose your room",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
        )

        rooms.forEach { room ->
            val isBookedForDates = room.id in bookedRoomIds
            val isTooSmall = room.maxGuests < guestsCount
            val isBookable = propertyAvailable && room.isAvailable && !isBookedForDates && !isTooSmall
            val isSelected = room.id == selectedRoomId && isBookable
            val unavailableLabel = when {
                !propertyAvailable -> "Unavailable"
                isBookedForDates -> "Booked"
                !room.isAvailable -> "Occupied"
                else -> "Too small"
            }

            Surface(
                onClick = { onHighlightRoom(room) },
                enabled = isBookable,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
                color = if (isSelected) SoftSageLight else AppSurface,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) ForestGreen else BorderLight,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppSurfaceSubtle),
                        ) {
                            StayPhotoImage(
                                model = room.primaryPhoto,
                                contentDescription = room.name,
                                contentScale = ContentScale.Crop,
                                fallbackResId = R.drawable.stay_room_city_view,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (!isBookable) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.52f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = unavailableLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = room.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Bed,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = "${room.bedConfig} · ${room.sizeSqm} m²",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                            Text(
                                text = if (isTooSmall) {
                                    "Fits up to ${room.maxGuests} guests"
                                } else {
                                    "Up to ${room.maxGuests} guests"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isTooSmall) WarmOrangeDeep else TextSecondary,
                            )
                        }
                    }

                    if (room.amenities.isNotEmpty()) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            room.amenities.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AppSurfaceSubtle,
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = DividerLight)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            val roomCurrency = LocalAppCurrency.current
                            val roomStrings = LocalAppStrings.current
                            Text(
                                text = roomCurrency.formatNightly(room.pricePerNightUsd),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isBookable) ForestGreen else TextSecondary,
                            )
                            Text(
                                text = roomStrings.perNight,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 1.dp),
                            )
                        }

                        if (isBookable) {
                            Button(
                                onClick = { onChooseRoom(room) },
                                shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) ForestGreen else SoftSage,
                                    contentColor = if (isSelected) Color.White else OnSoftSage,
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = if (isSelected) "Selected · Book" else "Select",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StatusCancelledBg,
                            ) {
                                Text(
                                    text = if (isBookedForDates) "Booked for dates" else unavailableLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StatusCancelledText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ListingDetailScreenPreview() {
    val sample = MockStayEaseRepository.sampleListings().first()
    StayEaseTheme {
        ListingDetailScreen(
            listing = sample,
            isSaved = true,
        )
    }
}
