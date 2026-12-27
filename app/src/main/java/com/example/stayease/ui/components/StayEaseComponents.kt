package com.example.stayease.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cottage
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.stayease.R
import com.example.stayease.model.Booking
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.model.StayType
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
import com.example.stayease.ui.theme.NavyGradientMid
import com.example.stayease.ui.theme.NavyGradientStart
import com.example.stayease.ui.theme.NavyPrimaryLight
import com.example.stayease.ui.theme.OnNavyContainerLight
import com.example.stayease.ui.theme.OutlineIvory
import com.example.stayease.ui.theme.StarGold
import com.example.stayease.ui.theme.StayCoral
import com.example.stayease.ui.theme.StayCoralDeep
import com.example.stayease.ui.theme.StayNavy
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun StayEaseLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    showLightBorder: Boolean = true,
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape((size.value * 0.24f).dp),
        color = StayNavy,
        border = if (showLightBorder) {
            BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
        } else {
            null
        },
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_stayease_logo),
            contentDescription = "Stayease Logo",
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun StayEaseWordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 22.sp,
    onDarkSurface: Boolean = true,
) {
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = if (onDarkSurface) Color.White else StayNavy,
                    fontWeight = FontWeight.ExtraBold,
                )
            ) {
                append("Stay")
            }
            withStyle(
                SpanStyle(
                    color = StayCoral,
                    fontWeight = FontWeight.Medium,
                )
            ) {
                append("ease")
            }
        },
        fontSize = fontSize,
        letterSpacing = (-0.4).sp,
        modifier = modifier,
    )
}

@Composable
fun StayEaseTopHeader(
    userName: String,
    unreadNotificationsCount: Int,
    onNotificationsClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSignedIn: Boolean = true,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = StayNavy,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StayEaseLogoMark(size = 40.dp)
                Column {
                    StayEaseWordmark(fontSize = 23.sp, onDarkSurface = true)
                    Text(
                        text = if (isSignedIn) "Hello, $userName" else "Explore Cambodia stays",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BadgedBox(
                    modifier = Modifier.padding(end = 4.dp),
                    badge = {
                        if (unreadNotificationsCount > 0) {
                            Badge(
                                containerColor = StayCoral,
                                contentColor = Color.White,
                                modifier = Modifier.border(1.5.dp, StayNavy, CircleShape),
                            ) {
                                Text(
                                    text = unreadNotificationsCount.toString(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    lineHeight = 11.sp,
                                )
                            }
                        }
                    },
                ) {
                    Surface(
                        onClick = onNotificationsClick,
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifications",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                Surface(
                    onClick = onSignOutClick,
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    color = if (isSignedIn) Color.White.copy(alpha = 0.18f) else StayCoral,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSignedIn) {
                                Icons.AutoMirrored.Outlined.Logout
                            } else {
                                Icons.AutoMirrored.Outlined.Login
                            },
                            contentDescription = if (isSignedIn) "Sign Out" else "Sign In",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StayEaseScreenHeader(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = StayNavy,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onBackClick,
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.18f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
    }
}

@Composable
fun SearchHeaderCard(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedCity: String,
    onCitySelected: (String) -> Unit,
    checkInDate: LocalDate,
    checkOutDate: LocalDate,
    onCheckInClick: () -> Unit,
    onCheckOutClick: () -> Unit,
    guestsCount: Int,
    onIncrementGuests: () -> Unit,
    onDecrementGuests: () -> Unit,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateDisplayFormatter = DateTimeFormatter.ofPattern("dd MMM")
    val cities = listOf("All", "Phnom Penh", "Siem Reap", "Kampot", "Kep")

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                cities.forEach { city ->
                    val isSelected = selectedCity.equals(city, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) NavyContainerLight else Color.Transparent
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) NavyPrimaryLight else OutlineIvory,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .clickable { onCitySelected(city) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = city,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) OnNavyContainerLight else InkPrimary,
                        )
                    }
                }
            }
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Search city or property (e.g. Siem Reap)",
                        color = InkSecondary,
                        fontSize = 14.sp,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Icon",
                        tint = InkSecondary,
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = OutlineIvory,
                    focusedBorderColor = NavyPrimaryLight,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                ),
                singleLine = true,
            )


            // 3. Date Selection Row (Check-in & Check-out)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // In Date Button
                OutlinedButton(
                    onClick = onCheckInClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = InkPrimary,
                    ),
                    border = BorderStroke(1.dp, OutlineIvory),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Check in",
                            tint = StayCoral,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "In: ${checkInDate.format(dateDisplayFormatter)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                // Out Date Button
                OutlinedButton(
                    onClick = onCheckOutClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = InkPrimary,
                    ),
                    border = BorderStroke(1.dp, OutlineIvory),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Check out",
                            tint = StayCoral,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Out: ${checkOutDate.format(dateDisplayFormatter)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // 4. Guests Counter & Filters Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Guests Stepper
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = "Guests",
                        tint = NavyPrimaryLight,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "$guestsCount Guests",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = onDecrementGuests,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Decrease",
                            tint = InkPrimary,
                        )
                    }

                    IconButton(
                        onClick = onIncrementGuests,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Increase",
                            tint = InkPrimary,
                        )
                    }
                }

                // Filters Button
                OutlinedButton(
                    onClick = onFilterClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = InkPrimary,
                    ),
                    border = BorderStroke(1.dp, OutlineIvory),
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filter",
                        tint = StayNavy,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Filters",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
fun ListingCardItem(
    listing: Listing,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSaved: Boolean = false,
    onToggleSave: (() -> Unit)? = null,
) {
    val primaryPhoto = listing.primaryPhoto

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Section with a bundled image behind any listing photo.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
            ) {
                AsyncImage(
                    model = primaryPhoto ?: R.drawable.stay_lobby_reception,
                    contentDescription = listing.title,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                )
                if (primaryPhoto != null) {
                    // Dark dimming overlay for contrast
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.15f),
                                        Color.Black.copy(alpha = 0.35f)
                                    )
                                )
                            )
                    )
                }

                // Center icon and stay name artwork when no photo is available
                if (primaryPhoto == null) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = getStayTypeIcon(listing.type),
                            contentDescription = listing.type.label,
                            tint = Color.White,
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = listing.title,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                // Top-Left Pill Tag (Hotel / Homestay / Guesthouse + Promo badge)
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NavyContainerLight)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = listing.type.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnNavyContainerLight,
                        )
                    }
                    if (listing.isPromotion) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(StayCoral)
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "-${listing.discountPercent}% OFF",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                            )
                        }
                    }
                }

                // Top-Right Save (Heart) Button
                if (onToggleSave != null) {
                    Surface(
                        onClick = onToggleSave,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(36.dp)
                            .align(Alignment.TopEnd),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.9f),
                        shadowElevation = 2.dp,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (isSaved) "Remove from saved" else "Save stay",
                                tint = if (isSaved) StayCoral else InkPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Bottom Information Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Title and Rating Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = listing.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = StarGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format("%.1f", listing.rating),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                    }
                }

                // Location Pin & Guest Capacity Row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = InkSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${listing.city} · Up to ${listing.maxGuests} guests",
                        fontSize = 13.sp,
                        color = InkSecondary,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Price and Instant Confirmation Badge Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$${listing.pricePerNightUsd}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimaryLight,
                        )
                        Text(
                            text = " / night",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }

                    Text(
                        text = "Instant Confirmation",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ConfirmedGreen,
                    )
                }
            }
        }
    }
}

/**
 * Booking Card Item matching MyTripsScreen mockup design.
 */
@Composable
fun BookingCardItem(
    booking: Booking,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
    showGuestDetails: Boolean = false,
) {
    val dateDisplayFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 1. Ref Code & Status Badge Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Ref: ${booking.referenceCode}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimaryLight,
                )

                val isConfirmed = booking.status == BookingStatus.CONFIRMED
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isConfirmed) ConfirmedGreenBg else CancelledRedBg)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (isConfirmed) "Confirmed" else "Cancelled",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isConfirmed) ConfirmedGreen else CancelledRed,
                    )
                }
            }

            // 2. Main Details Row (Thumbnail + Details)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Listing thumbnail, with the stay-type placeholder when no drawable is set.
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(NavyGradientStart, NavyGradientEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val bookingPhoto = booking.primaryPhoto
                    if (bookingPhoto != null) {
                        AsyncImage(
                            model = bookingPhoto,
                            contentDescription = booking.listingTitle,
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = getStayTypeIcon(booking.listingType),
                                contentDescription = booking.listingTitle,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = booking.listingTitle.take(6) + "...",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Info Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = booking.listingTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (booking.roomName.isNotBlank()) {
                        Text(
                            text = booking.roomName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StayCoralDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Text(
                        text = "${booking.listingCity} · ${booking.guestsCount} guests",
                        fontSize = 12.sp,
                        color = InkSecondary,
                    )

                    Text(
                        text = "${booking.checkInDate.format(dateDisplayFormatter)} → ${booking.checkOutDate.format(dateDisplayFormatter)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkPrimary,
                    )
                }
            }

            if (showGuestDetails) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = NavyContainerLight.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, OutlineIvory),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "Guest: ${booking.guestName}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                        val contactLine = listOfNotNull(
                            booking.guestPhone.takeIf { it.isNotBlank() },
                            booking.guestEmail.takeIf { it.isNotBlank() },
                        ).joinToString(" · ")
                        if (contactLine.isNotBlank()) {
                            Text(
                                text = contactLine,
                                fontSize = 11.sp,
                                color = InkSecondary,
                            )
                        }
                        if (booking.specialRequests.isNotBlank()) {
                            Text(
                                text = booking.specialRequests,
                                fontSize = 11.sp,
                                color = OnNavyContainerLight,
                                lineHeight = 15.sp,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = DividerIvory, thickness = 1.dp)

            // 3. Footer Row (Total Price & Cancel Button)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Total (${booking.totalNights} nights)",
                        fontSize = 11.sp,
                        color = InkSecondary,
                    )
                    Text(
                        text = "$${booking.totalPriceUsd} USD",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimaryLight,
                    )
                }

                if (booking.status == BookingStatus.CONFIRMED) {
                    OutlinedButton(
                        onClick = onCancelClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = CancelledRed,
                        ),
                        border = BorderStroke(1.dp, CancelledRed.copy(alpha = 0.65f)),
                    ) {
                        Text(
                            text = "Cancel Booking",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    Text(
                        text = "Booking Cancelled",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray,
                    )
                }
            }
        }
    }
}

/**
 * Filter Modal Dialog for adjusting price, stay types, etc.
 */
@Composable
fun FilterDialog(
    selectedTypes: Set<StayType>,
    onToggleType: (StayType) -> Unit,
    maxPrice: Int,
    onPriceChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    onApply: (() -> Unit)? = null,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Filter Stays",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                    )
                    IconButton(onClick = onDismiss) {
                        Text("✕", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                    }
                }

                Text(
                    text = "Stay Type",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )

                StayType.entries.forEach { type ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleType(type) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = type in selectedTypes,
                            onCheckedChange = { onToggleType(type) },
                        )
                        Text(text = type.label, fontSize = 14.sp, color = InkPrimary)
                    }
                }

                Text(
                    text = "Max Price per Night: $$maxPrice USD",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )

                RangeSlider(
                    value = 10f..maxPrice.toFloat(),
                    onValueChange = { range -> onPriceChange(range.endInclusive.toInt()) },
                    valueRange = 10f..500f,
                    steps = 49,
                )

                Button(
                    onClick = {
                        onDismiss()
                        onApply?.invoke()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StayCoral),
                ) {
                    Text("Apply Filters", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Material Date Picker Dialog wrapper.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDatePickerDialog(
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    minDate: LocalDate = LocalDate.now(),
) {
    val utcZone = ZoneId.of("UTC")
    val minDateUtcMillis = remember(minDate) {
        minDate.atStartOfDay(utcZone).toInstant().toEpochMilli()
    }
    val clampedInitial = if (initialDate.isBefore(minDate)) minDate else initialDate
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = clampedInitial.atStartOfDay(utcZone).toInstant().toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= minDateUtcMillis
            }
        },
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selectedDate = Instant.ofEpochMilli(millis)
                            .atZone(utcZone)
                            .toLocalDate()
                        onDateSelected(selectedDate)
                    }
                    onDismiss()
                }
            ) {
                Text("Select", fontWeight = FontWeight.Bold, color = NavyPrimaryLight)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun BookingStatusBadge(status: BookingStatus, modifier: Modifier = Modifier) {
    val bg = if (status == BookingStatus.CONFIRMED) ConfirmedGreenBg else CancelledRedBg
    val fg = if (status == BookingStatus.CONFIRMED) ConfirmedGreen else CancelledRed
    val label = if (status == BookingStatus.CONFIRMED) "Confirmed" else "Cancelled"

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg,
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun StayTypeBadge(type: StayType, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Text(
            text = type.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun ListingPhoto(
    photoResId: Int,
    title: String,
    stayType: StayType,
    modifier: Modifier = Modifier,
    photoUri: String? = null,
) {

    val fallbackContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            NavyGradientEnd,
                            NavyGradientMid,
                            NavyGradientStart,
                        )
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = when (stayType) {
                        StayType.HOTEL -> Icons.Default.Hotel
                        StayType.GUESTHOUSE -> Icons.Default.Apartment
                        StayType.HOMESTAY -> Icons.Default.Cottage
                    },
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(32.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }
    }

    val photoModel: Any? = photoUri?.takeIf { it.isNotBlank() } ?: photoResId.takeIf { it != 0 }
    if (photoModel == null) {
        Box(modifier = modifier) { fallbackContent() }
    } else {
        AsyncImage(
            model = photoModel,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    }
}

private fun getStayTypeIcon(type: StayType): ImageVector {
    return when (type) {
        StayType.HOTEL -> Icons.Default.Hotel
        StayType.HOMESTAY -> Icons.Default.Home
        StayType.GUESTHOUSE -> Icons.Default.Home
    }
}

enum class StayEaseBottomTab {
    SEARCH,
    SAVED,
    BOOKINGS,
    ACCOUNT,
}

@Composable
fun StayEaseFloatingBottomBar(
    selectedTab: StayEaseBottomTab,
    isSignedIn: Boolean,
    onTabSelected: (StayEaseBottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        Triple(StayEaseBottomTab.SEARCH, "Search", Icons.Outlined.Search),
        Triple(StayEaseBottomTab.SAVED, "Saved", Icons.Outlined.FavoriteBorder),
        Triple(StayEaseBottomTab.BOOKINGS, "Bookings", Icons.Outlined.WorkOutline),
        Triple(
            StayEaseBottomTab.ACCOUNT,
            if (isSignedIn) "Profile" else "Sign in",
            Icons.Outlined.AccountCircle,
        ),
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.96f),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, OutlineIvory),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { (tab, label, icon) ->
                val isSelected = tab == selectedTab
                val pillColor = animateColorAsState(
                    targetValue = if (isSelected) CoralContainerLight else Color.Transparent,
                    label = "tabPillColor",
                ).value
                val iconColor = animateColorAsState(
                    targetValue = if (isSelected) StayCoralDeep else InkPrimary,
                    label = "tabIconColor",
                ).value
                val labelColor = animateColorAsState(
                    targetValue = if (isSelected) StayNavy else InkPrimary,
                    label = "tabLabelColor",
                ).value

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(pillColor)
                        .clickable { onTabSelected(tab) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = iconColor,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
