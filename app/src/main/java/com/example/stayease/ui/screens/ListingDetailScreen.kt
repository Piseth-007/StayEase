
package com.example.stayease.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AirportShuttle
import androidx.compose.material.icons.filled.Balcony
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Desk
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.stayease.R
import com.example.stayease.data.MockStayEaseRepository
import com.example.stayease.model.Listing
import com.example.stayease.model.Review
import com.example.stayease.model.RoomOption
import com.example.stayease.model.calculateNights
import com.example.stayease.ui.components.AppDatePickerDialog
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.CancelledRed
import com.example.stayease.ui.theme.CancelledRedBg
import com.example.stayease.ui.theme.ConfirmedGreen
import com.example.stayease.ui.theme.ConfirmedGreenBg
import com.example.stayease.ui.theme.CoralContainerLight
import com.example.stayease.ui.theme.InkPrimary
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.NavyContainerLight
import com.example.stayease.ui.theme.NavyGradientStart
import com.example.stayease.ui.theme.OnCoralContainerLight
import com.example.stayease.ui.theme.OnNavyContainerLight
import com.example.stayease.ui.theme.OutlineIvory
import com.example.stayease.ui.theme.StarGold
import com.example.stayease.ui.theme.StayCoral
import com.example.stayease.ui.theme.StayCoralDeep
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.StayNavy
import com.example.stayease.ui.theme.SurfaceLight
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private val StayTint = NavyContainerLight
private val StayBackground = BackgroundLight

@Composable
fun ListingDetailScreen(
    listing: Listing,
    modifier: Modifier = Modifier,
    checkInDate: LocalDate = LocalDate.now().plusDays(2),
    checkOutDate: LocalDate = LocalDate.now().plusDays(4),
    guestsCount: Int = 2,
    bookedRoomIds: Set<String> = emptySet(),
    onCheckInDateChanged: (LocalDate) -> Unit = {},
    onCheckOutDateChanged: (LocalDate) -> Unit = {},
    onIncrementGuests: () -> Unit = {},
    onDecrementGuests: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onAddReview: ((stars: Int, comment: String) -> Unit)? = null,
    onSelectRoom: (RoomOption) -> Unit = {},
) {
    val context = LocalContext.current
    var userAddedReviews by remember(listing.id) { mutableStateOf<List<Review>>(emptyList()) }
    var showWriteReviewDialog by rememberSaveable { mutableStateOf(false) }
    var showCheckInPicker by remember { mutableStateOf(false) }
    var showCheckOutPicker by remember { mutableStateOf(false) }

    val rooms = remember(listing) { listing.effectiveRooms }
    val availableRooms = remember(rooms, listing.isAvailable, bookedRoomIds) {
        if (!listing.isAvailable) emptyList()
        else rooms.filter { it.isAvailable && it.id !in bookedRoomIds }
    }
    var selectedRoomId by remember(listing.id, bookedRoomIds) {
        mutableStateOf(availableRooms.firstOrNull()?.id)
    }
    val selectedRoom = availableRooms.firstOrNull { it.id == selectedRoomId }
        ?: availableRooms.firstOrNull()

    val allReviews = userAddedReviews + listing.reviews
    val averageRating = if (allReviews.isNotEmpty()) {
        allReviews.map { it.rating }.average()
    } else {
        listing.rating
    }
    val formattedRating = String.format(Locale.US, "%.1f", averageRating)

    Scaffold(
        modifier = modifier,
        containerColor = StayBackground,
        topBar = {
            Surface(color = StayNavy) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                        )
                    }

                    Text(
                        text = listing.city,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                shadowElevation = 12.dp,
                color = SurfaceLight,
                border = BorderStroke(1.dp, OutlineIvory),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (selectedRoom != null) {
                            Text(
                                text = selectedRoom.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StayCoralDeep,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$${selectedRoom?.pricePerNightUsd ?: listing.pricePerNightUsd}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = StayNavy
                            )
                            Text(
                                text = " / night",
                                fontSize = 14.sp,
                                color = InkSecondary
                            )
                        }
                        Text(
                            text = if (selectedRoom != null) {
                                "Next: Complete guest info"
                            } else {
                                "No rooms currently available"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selectedRoom != null) ConfirmedGreen else CancelledRed,
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = { selectedRoom?.let(onSelectRoom) },
                        enabled = selectedRoom != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StayCoral,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Text(
                            text = "Book Room",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Property image carousel
            val photos = listing.allPhotos
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                StayNavy,
                                NavyGradientStart
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (photos.isNotEmpty()) {
                    val pagerState = rememberPagerState(pageCount = { photos.size })
                    val coroutineScope = rememberCoroutineScope()

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        AsyncImage(
                            model = photos[page],
                            contentDescription = "${listing.title} photo ${page + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    // Bottom gradient scrim for crisp indicator legibility
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.45f),
                                    )
                                )
                            )
                    )

                    if (photos.size > 1) {
                        // Previous / Next arrows for quick tap navigation
                        if (pagerState.currentPage > 0) {
                            Surface(
                                onClick = {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 12.dp)
                                    .size(34.dp),
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.42f),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "Previous photo",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }

                        if (pagerState.currentPage < photos.lastIndex) {
                            Surface(
                                onClick = {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 12.dp)
                                    .size(34.dp),
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.42f),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Next photo",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }

                        // Animated pill page indicator dots
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp)
                                .clip(CircleShape)
                                .background(Color(0x9914324A))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            repeat(photos.size) { index ->
                                val isSelected = pagerState.currentPage == index
                                val dotWidth by animateDpAsState(
                                    targetValue = if (isSelected) 18.dp else 7.dp,
                                    label = "carouselDotWidth",
                                )
                                Box(
                                    modifier = Modifier
                                        .height(7.dp)
                                        .width(dotWidth)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) StayCoral else Color.White.copy(alpha = 0.55f)
                                        )
                                        .clickable {
                                            coroutineScope.launch {
                                                pagerState.animateScrollToPage(index)
                                            }
                                        }
                                )
                            }
                        }

                        // Photo counter badge (e.g. 1 / 4)
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 14.dp, bottom = 12.dp),
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xB314324A),
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1} / ${photos.size}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "⌂",
                            fontSize = 75.sp,
                            color = Color.White
                        )
                        Text(
                            text = listing.title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                // Category and rating
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = StayTint,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = listing.type.label,
                            modifier = Modifier.padding(
                                horizontal = 13.dp,
                                vertical = 7.dp
                            ),
                            color = StayNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = StarGold
                        )
                        Text(
                            text = " $formattedRating",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        if (allReviews.isNotEmpty()) {
                            Text(
                                text = " (${allReviews.size})",
                                fontSize = 14.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(15.dp))

                // Property name
                Text(
                    text = listing.title,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 32.sp
                )

                Spacer(Modifier.height(7.dp))

                Text(
                    text = "Hosted by ${listing.hostName} · Up to ${listing.maxGuests} guests",
                    fontSize = 15.sp,
                    color = Color.DarkGray
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = StayNavy,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = listing.address,
                        fontSize = 14.sp,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.Medium,
                    )
                }

                Spacer(Modifier.height(22.dp))

                // Description
                Text(
                    text = listing.description,
                    fontSize = 16.sp,
                    lineHeight = 25.sp,
                    color = InkPrimary.copy(alpha = 0.86f)
                )

                Spacer(Modifier.height(22.dp))

                // Interactive Trip Dates & Guests Bar (lets users change dates even when coming from Home)
                TripDatesAndGuestsCard(
                    checkInDate = checkInDate,
                    checkOutDate = checkOutDate,
                    guestsCount = guestsCount,
                    onCheckInClick = { showCheckInPicker = true },
                    onCheckOutClick = { showCheckOutPicker = true },
                    onIncrementGuests = onIncrementGuests,
                    onDecrementGuests = onDecrementGuests,
                )

                Spacer(Modifier.height(22.dp))

                // Available Rooms Section (Multi-Room Selection)
                AvailableRoomsSection(
                    rooms = rooms,
                    propertyAvailable = listing.isAvailable,
                    bookedRoomIds = bookedRoomIds,
                    guestsCount = guestsCount,
                    selectedRoomId = selectedRoom?.id,
                    onHighlightRoom = { room ->
                        if (listing.isAvailable && room.isAvailable && room.id !in bookedRoomIds) {
                            selectedRoomId = room.id
                        }
                    },
                    onChooseRoom = { room ->
                        selectedRoomId = room.id
                        onSelectRoom(room)
                    },
                )

                Spacer(Modifier.height(26.dp))

                // Amenities
                Text(
                    text = "Amenities",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.horizontalScroll(
                        rememberScrollState()
                    ),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    listing.amenities.forEach { amenity ->
                        AmenityChip(amenity)
                    }
                }

                Spacer(Modifier.height(26.dp))

                // Location Section
                ListingLocationSection(
                    listing = listing,
                    onOpenMaps = {
                        val uri = Uri.parse(
                            "geo:${listing.latitude},${listing.longitude}?q=${listing.latitude},${listing.longitude}(${Uri.encode(listing.title)})"
                        )
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            // No maps app installed on device
                        }
                    },
                )

                Spacer(Modifier.height(26.dp))

                // Reviews & Rating Section
                ListingReviewsSection(
                    formattedRating = formattedRating,
                    averageRating = averageRating,
                    reviews = allReviews,
                    onWriteReviewClick = { showWriteReviewDialog = true },
                )

                Spacer(Modifier.height(24.dp))

                // Cancellation Policy Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, OutlineIvory),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = StayNavy,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Cancellation Policy",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                            )
                            Text(
                                text = listing.cancellationPolicy,
                                fontSize = 13.sp,
                                color = InkSecondary,
                                lineHeight = 19.sp,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(25.dp))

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

    if (showWriteReviewDialog) {
        WriteReviewDialog(
            listingTitle = listing.title,
            onDismiss = { showWriteReviewDialog = false },
            onSubmit = { stars, comment ->
                if (onAddReview != null) {
                    onAddReview(stars, comment)
                } else {
                    val newReview = Review(
                        id = "rev-local-${System.currentTimeMillis()}",
                        authorName = "You",
                        rating = stars.toDouble(),
                        comment = comment.trim(),
                        dateLabel = "Just now",
                        verifiedStay = true,
                    )
                    userAddedReviews = listOf(newReview) + userAddedReviews
                }
                showWriteReviewDialog = false
            },
        )
    }
}

@Composable
private fun ListingLocationSection(
    listing: Listing,
    onOpenMaps: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Location",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, OutlineIvory),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Stylized Coastal Map Preview Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFE2EBF2),
                                    Color(0xFFF0EBE1),
                                    Color(0xFFE2EBF2),
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    // Decorative subtle map road lines
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(Color.White.copy(alpha = 0.65f))
                    )
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(Color.White.copy(alpha = 0.65f))
                    )

                    // Center Location Pin
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            color = StayNavy,
                            shadowElevation = 6.dp,
                            border = BorderStroke(2.dp, Color.White),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.94f),
                            shadowElevation = 2.dp,
                        ) {
                            Text(
                                text = "${listing.city}, Cambodia",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StayNavy,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    // Coordinates pill
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xB314324A),
                    ) {
                        Text(
                            text = String.format(
                                Locale.US,
                                "%.4f° N, %.4f° E",
                                listing.latitude,
                                listing.longitude,
                            ),
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }

                // Address + Open in Maps button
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
                            text = listing.address,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary,
                        )
                        Text(
                            text = "${listing.city}, Cambodia",
                            fontSize = 12.sp,
                            color = InkSecondary,
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Surface(
                        onClick = onOpenMaps,
                        shape = RoundedCornerShape(10.dp),
                        color = NavyContainerLight,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = "Open in Maps",
                                tint = StayNavy,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Maps",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = StayNavy,
                            )
                        }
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
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Reviews & Rating",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
            )
            Surface(
                onClick = onWriteReviewClick,
                shape = RoundedCornerShape(999.dp),
                color = NavyContainerLight.copy(alpha = 0.7f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.RateReview,
                        contentDescription = "Write a review",
                        tint = StayNavy,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Write Review",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StayNavy,
                    )
                }
            }
        }

        // Rating Summary Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, OutlineIvory),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = formattedRating,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = StayNavy,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(5) { index ->
                            Icon(
                                imageVector = if (index < averageRating.toInt()) {
                                    Icons.Default.Star
                                } else {
                                    Icons.Outlined.StarOutline
                                },
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                    Text(
                        text = if (reviews.size == 1) "1 review" else "${reviews.size} reviews",
                        fontSize = 12.sp,
                        color = InkSecondary,
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(68.dp)
                        .background(OutlineIvory)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    RatingCategoryBar("Cleanliness", (averageRating / 5.0).toFloat().coerceIn(0f, 1f))
                    RatingCategoryBar("Location", ((averageRating + 0.1) / 5.0).toFloat().coerceIn(0f, 1f))
                    RatingCategoryBar("Value", ((averageRating - 0.1) / 5.0).toFloat().coerceIn(0f, 1f))
                }
            }
        }

        // Individual Reviews
        if (reviews.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, OutlineIvory),
            ) {
                Text(
                    text = "No guest reviews yet. Be the first to share your experience!",
                    fontSize = 13.sp,
                    color = InkSecondary,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            reviews.forEach { review ->
                ReviewItemCard(review = review)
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
            fontSize = 12.sp,
            color = InkSecondary,
            modifier = Modifier.width(68.dp),
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = StayCoral,
            trackColor = CoralContainerLight,
        )
    }
}

@Composable
private fun ReviewItemCard(review: Review) {
    val initials = review.authorName
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "G" }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineIvory),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(NavyContainerLight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initials,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnNavyContainerLight,
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = review.authorName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                            )
                            if (review.verifiedStay) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = ConfirmedGreenBg,
                                ) {
                                    Text(
                                        text = "Verified",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ConfirmedGreen,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = review.dateLabel,
                            fontSize = 11.sp,
                            color = InkSecondary,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CoralContainerLight,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = StayCoral,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f", review.rating),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnCoralContainerLight,
                        )
                    }
                }
            }

            Text(
                text = review.comment,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = InkPrimary.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun WriteReviewDialog(
    listingTitle: String,
    onDismiss: () -> Unit,
    onSubmit: (stars: Int, comment: String) -> Unit,
) {
    var selectedStars by rememberSaveable { mutableIntStateOf(5) }
    var comment by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Review $listingTitle",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                fontSize = 18.sp,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Tap a star to rate your stay",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { selectedStars = star }) {
                            Icon(
                                imageVector = if (star <= selectedStars) {
                                    Icons.Default.Star
                                } else {
                                    Icons.Outlined.StarOutline
                                },
                                contentDescription = "$star stars",
                                tint = StarGold,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Your review") },
                    placeholder = { Text("Share what you liked about the room, host, or location...") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StayNavy,
                        focusedLabelColor = StayNavy,
                        cursorColor = StayNavy,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFF64748B))
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedStars, comment) },
                enabled = comment.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = StayNavy),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("Post Review", color = Color.White)
            }
        },
    )
}

@Composable
private fun AmenityChip(name: String) {
    val amenityIcon = when {
        name.contains("wifi", ignoreCase = true) || name.contains("wi-fi", ignoreCase = true) ->
            Icons.Default.Wifi

        name.contains("pool", ignoreCase = true) ->
            Icons.Default.Pool

        name.contains("breakfast", ignoreCase = true) || name.contains("cafe", ignoreCase = true) ->
            Icons.Default.FreeBreakfast

        name.contains("air", ignoreCase = true) || name.contains("ac", ignoreCase = true) ->
            Icons.Default.AcUnit

        name.contains("parking", ignoreCase = true) ->
            Icons.Default.LocalParking

        name.contains("airport", ignoreCase = true) || name.contains("pickup", ignoreCase = true) ->
            Icons.Default.AirportShuttle

        name.contains("desk", ignoreCase = true) ->
            Icons.Default.Desk

        name.contains("balcony", ignoreCase = true) || name.contains("terrace", ignoreCase = true) ->
            Icons.Default.Balcony

        name.contains("spa", ignoreCase = true) || name.contains("massage", ignoreCase = true) ->
            Icons.Default.Spa

        name.contains("24h", ignoreCase = true) ->
            Icons.Default.Schedule

        else -> Icons.Default.CheckCircle
    }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.dp, OutlineIvory),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 10.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                amenityIcon,
                contentDescription = null,
                tint = StayNavy,
                modifier = Modifier.size(19.dp)
            )

            Spacer(Modifier.width(7.dp))

            Text(
                text = name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = InkPrimary,
            )
        }
    }
}

@Composable
private fun TripDatesAndGuestsCard(
    checkInDate: LocalDate,
    checkOutDate: LocalDate,
    guestsCount: Int,
    onCheckInClick: () -> Unit,
    onCheckOutClick: () -> Unit,
    onIncrementGuests: () -> Unit,
    onDecrementGuests: () -> Unit,
) {
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd MMM", Locale.US) }
    val nights = calculateNights(checkInDate, checkOutDate)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineIvory),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Your Stay Dates",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NavyContainerLight,
                ) {
                    Text(
                        text = "$nights ${if (nights == 1) "night" else "nights"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnNavyContainerLight,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onCheckInClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = BackgroundLight,
                    border = BorderStroke(1.dp, OutlineIvory),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Check-in date",
                            tint = StayCoral,
                            modifier = Modifier.size(14.dp),
                        )
                        Column {
                            Text(
                                text = "Check-in",
                                fontSize = 10.sp,
                                color = InkSecondary,
                            )
                            Text(
                                text = checkInDate.format(dateFmt),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                            )
                        }
                    }
                }

                Surface(
                    onClick = onCheckOutClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = BackgroundLight,
                    border = BorderStroke(1.dp, OutlineIvory),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Check-out date",
                            tint = StayNavy,
                            modifier = Modifier.size(14.dp),
                        )
                        Column {
                            Text(
                                text = "Check-out",
                                fontSize = 10.sp,
                                color = InkSecondary,
                            )
                            Text(
                                text = checkOutDate.format(dateFmt),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                            )
                        }
                    }
                }

                // Inline Guests Stepper
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BackgroundLight,
                    border = BorderStroke(1.dp, OutlineIvory),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            onClick = onDecrementGuests,
                            enabled = guestsCount > 1,
                            modifier = Modifier.size(26.dp),
                            shape = CircleShape,
                            color = if (guestsCount > 1) Color.White else OutlineIvory.copy(alpha = 0.5f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Decrease guests",
                                    tint = if (guestsCount > 1) StayNavy else InkSecondary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$guestsCount",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkPrimary,
                            )
                            Text(
                                text = if (guestsCount == 1) "guest" else "guests",
                                fontSize = 9.sp,
                                color = InkSecondary,
                            )
                        }

                        Surface(
                            onClick = onIncrementGuests,
                            enabled = guestsCount < 10,
                            modifier = Modifier.size(26.dp),
                            shape = CircleShape,
                            color = if (guestsCount < 10) StayNavy else OutlineIvory.copy(alpha = 0.5f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increase guests",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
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
    val availableCount = if (!propertyAvailable) {
        0
    } else {
        rooms.count { it.isAvailable && it.id !in bookedRoomIds }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Available Rooms",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
                Text(
                    text = "Choose a room to continue to guest details",
                    fontSize = 12.sp,
                    color = InkSecondary,
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (availableCount > 0) ConfirmedGreenBg else CancelledRedBg,
            ) {
                Text(
                    text = "$availableCount/${rooms.size} open",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (availableCount > 0) ConfirmedGreen else CancelledRed,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        rooms.forEach { room ->
            val isBookedForDates = room.id in bookedRoomIds
            val isBookable = propertyAvailable && room.isAvailable && !isBookedForDates
            val isSelected = room.id == selectedRoomId && isBookable
            val unavailableLabel = when {
                !propertyAvailable -> "Paused"
                isBookedForDates -> "Booked"
                else -> "Sold Out"
            }

            Surface(
                onClick = { onHighlightRoom(room) },
                enabled = isBookable,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) Color(0xFFFFFAF8) else Color.White,
                border = BorderStroke(
                    width = if (isSelected) 1.8.dp else 1.dp,
                    color = if (isSelected) StayCoral else OutlineIvory,
                ),
                shadowElevation = if (isSelected) 3.dp else 1.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NavyContainerLight),
                        ) {
                            AsyncImage(
                                model = room.primaryPhoto ?: R.drawable.stay_room_city_view,
                                contentDescription = room.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (!isBookable) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.56f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = unavailableLabel,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = room.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isBookable) InkPrimary else InkSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = StayCoral,
                                        modifier = Modifier.size(20.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected room",
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bed,
                                        contentDescription = null,
                                        tint = InkSecondary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = room.bedConfig,
                                        fontSize = 12.sp,
                                        color = InkSecondary,
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SquareFoot,
                                        contentDescription = null,
                                        tint = InkSecondary,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = "${room.sizeSqm} m²",
                                        fontSize = 12.sp,
                                        color = InkSecondary,
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.People,
                                    contentDescription = null,
                                    tint = if (room.maxGuests < guestsCount) StayCoralDeep else StayNavy,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (room.maxGuests < guestsCount) {
                                        "Max ${room.maxGuests} guests (adjusted on booking)"
                                    } else {
                                        "Up to ${room.maxGuests} guests"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (room.maxGuests < guestsCount) StayCoralDeep else StayNavy,
                                )
                            }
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
                                    color = BackgroundLight,
                                ) {
                                    Text(
                                        text = tag,
                                        fontSize = 11.sp,
                                        color = InkPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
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
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$${room.pricePerNightUsd}",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isBookable) StayNavy else InkSecondary,
                            )
                            Text(
                                text = " / night",
                                fontSize = 12.sp,
                                color = InkSecondary,
                                modifier = Modifier.padding(bottom = 2.dp),
                            )
                        }

                        if (isBookable) {
                            Button(
                                onClick = { onChooseRoom(room) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) StayCoral else StayNavy,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = "Select Room",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CancelledRedBg,
                            ) {
                                Text(
                                    text = if (isBookedForDates) "Booked for dates" else unavailableLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CancelledRed,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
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
    StayEaseTheme {
        ListingDetailScreen(
            listing = MockStayEaseRepository.sampleListings().first(),
        )
    }
}
