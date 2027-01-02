package com.example.stayease.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Cottage
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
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
import com.example.stayease.preferences.LocalAppCurrency
import com.example.stayease.preferences.LocalAppStrings
import com.example.stayease.ui.theme.AppBackground
import com.example.stayease.ui.theme.AppSurface
import com.example.stayease.ui.theme.AppSurfaceSubtle
import com.example.stayease.ui.theme.BorderLight
import com.example.stayease.ui.theme.DividerLight
import com.example.stayease.ui.theme.ForestGreen
import com.example.stayease.ui.theme.OnSoftSage
import com.example.stayease.ui.theme.OnWarmOrangeSoft
import com.example.stayease.ui.theme.SoftSage
import com.example.stayease.ui.theme.SoftSageLight
import com.example.stayease.ui.theme.StatusCancelledBg
import com.example.stayease.ui.theme.StatusCancelledText
import com.example.stayease.ui.theme.StatusCompletedBg
import com.example.stayease.ui.theme.StatusCompletedText
import com.example.stayease.ui.theme.StatusConfirmedBg
import com.example.stayease.ui.theme.StatusConfirmedText
import com.example.stayease.ui.theme.StatusPendingBg
import com.example.stayease.ui.theme.StatusPendingText
import com.example.stayease.ui.theme.StatusRejectedBg
import com.example.stayease.ui.theme.StatusRejectedText
import com.example.stayease.ui.theme.StayEaseSpacing
import com.example.stayease.ui.theme.TextPrimary
import com.example.stayease.ui.theme.TextSecondary
import com.example.stayease.ui.theme.WarmOrange
import com.example.stayease.ui.theme.WarmOrangeSoft
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateDisplayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM", Locale.US)

// =============================================================================
// Brand Marks & Headers
// =============================================================================

@Composable
fun StayEaseLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    elevated: Boolean = false,
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.24f),
        color = ForestGreen,
        shadowElevation = if (elevated) 2.dp else 0.dp,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_stayease_logo),
            contentDescription = "StayEase logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun StayEaseWordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 22.sp,
    onDarkSurface: Boolean = false,
) {
    val stayColor = if (onDarkSurface) Color.White else ForestGreen
    val easeColor = if (onDarkSurface) WarmOrange else TextPrimary

    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = stayColor,
                    fontWeight = FontWeight.Bold,
                )
            ) {
                append("Stay")
            }
            withStyle(
                SpanStyle(
                    color = easeColor,
                    fontWeight = FontWeight.Medium,
                )
            ) {
                append("Ease")
            }
        },
        fontSize = fontSize,
        letterSpacing = (-0.4).sp,
        modifier = modifier,
    )
}

/**
 * Clean light top header for secondary & tab screens (Favorites, Bookings, etc.).
 */
@Composable
fun StayEaseScreenHeader(
    title: String,
    onBackClick: (() -> Unit)? = null,
    subtitle: String? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AppBackground,
    ) {
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = if (onBackClick != null) 4.dp else StayEaseSpacing.screenHorizontal,
                        end = StayEaseSpacing.screenHorizontal,
                        top = StayEaseSpacing.sm,
                        bottom = StayEaseSpacing.sm,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary,
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (trailingAction != null) {
                    trailingAction()
                }
            }
            HorizontalDivider(color = DividerLight, thickness = 1.dp)
        }
    }
}

@Composable
fun StayEaseTopHeader(
    userName: String,
    unreadNotificationsCount: Int,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    greetingText: String = "Find your next room",
    isSignedIn: Boolean = true,
) {
    val initials = remember(userName) {
        userName.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "G" }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AppBackground,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = StayEaseSpacing.screenHorizontal, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (isSignedIn) "Hello, ${userName.substringBefore(" ")}" else "Welcome to StayEase",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = greetingText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(StayEaseSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Subtle Notification Button
                Surface(
                    onClick = onNotificationsClick,
                    shape = CircleShape,
                    color = AppSurface,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = TextPrimary,
                            modifier = Modifier.size(21.dp),
                        )
                        if (unreadNotificationsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 10.dp, end = 10.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(WarmOrange),
                            )
                        }
                    }
                }

                // Clean Profile Avatar Button
                Surface(
                    onClick = onProfileClick,
                    shape = CircleShape,
                    color = if (isSignedIn) SoftSage else AppSurface,
                    border = BorderStroke(1.dp, if (isSignedIn) SoftSage else BorderLight),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isSignedIn) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = ForestGreen,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.PersonOutline,
                                contentDescription = "Profile",
                                tint = TextPrimary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// Property Card (Photo-first, Clean Hierarchy — Explore & Favorites)
// =============================================================================

@Composable
fun ListingCardItem(
    listing: Listing,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSaved: Boolean = false,
    onToggleSave: (() -> Unit)? = null,
) {
    val startingPrice = listing.availableRooms.minOfOrNull { it.pricePerNightUsd }
        ?: listing.pricePerNightUsd
    val openRoomsCount = listing.availableRooms.size

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
        color = AppSurface,
        border = BorderStroke(1.dp, BorderLight),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Primary Visual: Clean, unobstructed property photograph
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(204.dp)
                    .background(AppSurfaceSubtle),
            ) {
                StayPhotoImage(
                    model = listing.primaryPhoto,
                    contentDescription = listing.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )

                // Restrained category pill (top-left)
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = AppSurface.copy(alpha = 0.92f),
                ) {
                    Text(
                        text = listing.type.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                // Favorite Action Button (top-right, comfortable 38dp target)
                if (onToggleSave != null) {
                    Surface(
                        onClick = onToggleSave,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(38.dp),
                        shape = CircleShape,
                        color = AppSurface.copy(alpha = 0.92f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isSaved) "Remove from favorites" else "Save to favorites",
                                tint = if (isSaved) WarmOrange else TextPrimary,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }

            // Focused Information Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(StayEaseSpacing.md),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = WarmOrange,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f", listing.rating),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = listing.address.ifBlank { listing.city },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                val roomInfo = buildString {
                    append("Up to ${listing.maxGuests} guests")
                    if (openRoomsCount > 0) {
                        append(" · $openRoomsCount ${if (openRoomsCount == 1) "room" else "rooms"}")
                    }
                    listing.amenities.firstOrNull()?.let { amenity ->
                        append(" · $amenity")
                    }
                }
                Text(
                    text = roomInfo,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(2.dp))
                HorizontalDivider(color = DividerLight, thickness = 1.dp)
                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val currency = LocalAppCurrency.current
                    val strings = LocalAppStrings.current
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (listing.isPromotion) {
                            Text(
                                text = currency.formatNightly(listing.originalPriceUsd),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textDecoration = TextDecoration.LineThrough,
                            )
                        }
                        Text(
                            text = currency.formatNightly(startingPrice),
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen,
                        )
                        Text(
                            text = strings.perNight,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 1.dp),
                        )
                    }

                    if (listing.isPromotion) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = WarmOrangeSoft,
                        ) {
                            Text(
                                text = "${listing.discountPercent}% off",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnWarmOrangeSoft,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    } else if (!listing.isAvailable || openRoomsCount == 0) {
                        Text(
                            text = strings.unavailable,
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusCancelledText,
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// Booking Status & Booking Card (Pending / Confirmed / Completed / Cancelled / Rejected)
// =============================================================================

enum class BookingDisplayStatus(val label: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled"),
    REJECTED("Rejected"),
}

fun Booking.toDisplayStatus(today: LocalDate = LocalDate.now()): BookingDisplayStatus {
    return when (status) {
        BookingStatus.CANCELLED -> BookingDisplayStatus.CANCELLED
        BookingStatus.CONFIRMED -> if (checkOutDate.isBefore(today)) {
            BookingDisplayStatus.COMPLETED
        } else {
            BookingDisplayStatus.CONFIRMED
        }
    }
}

@Composable
fun BookingDisplayStatusBadge(
    status: BookingDisplayStatus,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = when (status) {
        BookingDisplayStatus.CONFIRMED -> StatusConfirmedBg to StatusConfirmedText
        BookingDisplayStatus.PENDING -> StatusPendingBg to StatusPendingText
        BookingDisplayStatus.COMPLETED -> StatusCompletedBg to StatusCompletedText
        BookingDisplayStatus.CANCELLED -> StatusCancelledBg to StatusCancelledText
        BookingDisplayStatus.REJECTED -> StatusRejectedBg to StatusRejectedText
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
    ) {
        Text(
            text = status.label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun BookingStatusBadge(status: BookingStatus, modifier: Modifier = Modifier) {
    val mapped = when (status) {
        BookingStatus.CONFIRMED -> BookingDisplayStatus.CONFIRMED
        BookingStatus.CANCELLED -> BookingDisplayStatus.CANCELLED
    }
    BookingDisplayStatusBadge(status = mapped, modifier = modifier)
}

@Composable
fun BookingCardItem(
    booking: Booking,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
    showGuestDetails: Boolean = false,
    onListingClick: (() -> Unit)? = null,
    receiptPhotoPath: String? = null,
    onAttachReceiptClick: (() -> Unit)? = null,
    onViewReceiptClick: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null,
) {
    val currency = LocalAppCurrency.current
    val strings = LocalAppStrings.current
    val displayStatus = remember(booking.status, booking.checkOutDate) {
        booking.toDisplayStatus()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onListingClick != null) Modifier.clickable(onClick = onListingClick)
                else Modifier
            ),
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
            // 1. Property Thumbnail + Title + Subtle Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                ListingPhoto(
                    photoResId = booking.listingPhotoUrl,
                    photoUri = booking.listingPhotoUri,
                    title = booking.listingTitle,
                    stayType = booking.listingType,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = booking.listingTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BookingDisplayStatusBadge(status = displayStatus)
                    }

                    if (booking.roomName.isNotBlank()) {
                        Text(
                            text = booking.roomName,
                            style = MaterialTheme.typography.bodySmall,
                            color = ForestGreen,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Text(
                        text = "${booking.listingCity} · Ref ${booking.referenceCode}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // 2. Date & Guest Summary Strip (Subtle neutral background)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = AppSurfaceSubtle,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${booking.checkInDate.format(dateDisplayFormatter)} – ${booking.checkOutDate.format(dateDisplayFormatter)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "${strings.nightsText(booking.totalNights)} · ${strings.guestsText(booking.guestsCount)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                    )
                }
            }

            // Optional Admin Guest Info Strip
            if (showGuestDetails) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = SoftSageLight,
                    border = BorderStroke(1.dp, BorderLight),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Guest: ${booking.guestName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                        )
                        val contactLine = listOfNotNull(
                            booking.guestPhone.takeIf { it.isNotBlank() },
                            booking.guestEmail.takeIf { it.isNotBlank() },
                        ).joinToString(" · ")
                        if (contactLine.isNotBlank()) {
                            Text(
                                text = contactLine,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                        }
                        if (booking.specialRequests.isNotBlank()) {
                            Text(
                                text = booking.specialRequests,
                                style = MaterialTheme.typography.labelMedium,
                                color = OnSoftSage,
                            )
                        }
                    }
                }
            }

            // Optional On-Device Receipt Photo Strip (stored only in app filesDir)
            if (!receiptPhotoPath.isNullOrBlank()) {
                Surface(
                    onClick = { onViewReceiptClick?.invoke() ?: onAttachReceiptClick?.invoke() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = SoftSageLight,
                    border = BorderStroke(1.dp, BorderLight),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StayPhotoImage(
                            model = File(receiptPhotoPath),
                            contentDescription = "Saved booking receipt",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = strings.receiptPhotoSaved,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                            )
                            Text(
                                text = strings.receiptStoredOnDevice,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = DividerLight, thickness = 1.dp)

            // 3. Footer: Total Price & Contextual Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = strings.totalAmount,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                    Text(
                        text = currency.formatTotal(booking.totalPriceUsd),
                        style = MaterialTheme.typography.titleSmall,
                        color = ForestGreen,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onAttachReceiptClick != null) {
                        IconButton(
                            onClick = onAttachReceiptClick,
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                                contentDescription = if (receiptPhotoPath != null) "Update receipt photo" else "Add receipt photo",
                                tint = if (receiptPhotoPath != null) ForestGreen else TextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    if (onShareClick != null) {
                        IconButton(
                            onClick = onShareClick,
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share booking",
                                tint = TextSecondary,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }

                    when (displayStatus) {
                        BookingDisplayStatus.CONFIRMED,
                        BookingDisplayStatus.PENDING -> {
                            OutlinedButton(
                                onClick = onCancelClick,
                                shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = AppSurface,
                                    contentColor = StatusRejectedText,
                                ),
                                border = BorderStroke(1.dp, BorderLight),
                            ) {
                                Text(
                                    text = strings.cancel,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                        BookingDisplayStatus.COMPLETED -> {
                            if (onListingClick != null) {
                                TextButton(onClick = onListingClick) {
                                    Text(
                                        text = strings.viewProperty,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ForestGreen,
                                    )
                                }
                            } else {
                                Text(
                                    text = strings.stayCompleted,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary,
                                )
                            }
                        }
                        BookingDisplayStatus.CANCELLED -> {
                            Text(
                                text = strings.cancelledLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                        }
                        BookingDisplayStatus.REJECTED -> {
                            Text(
                                text = strings.requestDeclined,
                                style = MaterialTheme.typography.labelMedium,
                                color = StatusRejectedText,
                            )
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// Restrained Filter Modal (Categories, Price Range, Facilities, Availability)
// =============================================================================

private val CommonFilterFacilities = listOf(
    "Free Wi-Fi",
    "Air Conditioning",
    "Work Desk",
    "Private Balcony",
    "Rooftop Pool",
    "Free Parking",
    "Breakfast Included",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterDialog(
    selectedTypes: Set<StayType>,
    onToggleType: (StayType) -> Unit,
    maxPrice: Int,
    onPriceChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    onApply: (() -> Unit)? = null,
    minPrice: Int = 0,
    onMinPriceChange: ((Int) -> Unit)? = null,
    selectedAmenities: Set<String> = emptySet(),
    onToggleAmenity: ((String) -> Unit)? = null,
    onlyAvailable: Boolean = true,
    onOnlyAvailableChange: ((Boolean) -> Unit)? = null,
    onReset: (() -> Unit)? = null,
) {
    val currency = LocalAppCurrency.current
    val strings = LocalAppStrings.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AppSurface,
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.filterRooms,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = strings.close,
                            tint = TextSecondary,
                        )
                    }
                }

                // 1. Room Categories
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.propertyCategory,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StayType.entries.forEach { type ->
                            val selected = type in selectedTypes
                            FilterOptionChip(
                                label = type.label,
                                selected = selected,
                                onClick = { onToggleType(type) },
                            )
                        }
                    }
                }

                HorizontalDivider(color = DividerLight)

                // 2. Price Range
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.priceRange,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${currency.formatRange(minPrice, maxPrice)} ${strings.perNight}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestGreen,
                        )
                    }

                    RangeSlider(
                        value = minPrice.toFloat().coerceIn(0f, 300f)..maxPrice.toFloat().coerceIn(10f, 300f),
                        onValueChange = { range ->
                            onMinPriceChange?.invoke(range.start.toInt())
                            onPriceChange(range.endInclusive.toInt().coerceAtLeast(10))
                        },
                        valueRange = 0f..300f,
                        colors = SliderDefaults.colors(
                            thumbColor = ForestGreen,
                            activeTrackColor = ForestGreen,
                            inactiveTrackColor = SoftSage,
                        ),
                    )
                }

                // 3. Facilities (when callback wired)
                if (onToggleAmenity != null) {
                    HorizontalDivider(color = DividerLight)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = strings.facilities,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CommonFilterFacilities.forEach { facility ->
                                FilterOptionChip(
                                    label = facility,
                                    selected = facility in selectedAmenities,
                                    onClick = { onToggleAmenity(facility) },
                                )
                            }
                        }
                    }
                }

                // 4. Availability Switch
                if (onOnlyAvailableChange != null) {
                    HorizontalDivider(color = DividerLight)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.availableRoomsOnly,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                            )
                            Text(
                                text = strings.availableRoomsSubtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = onlyAvailable,
                            onCheckedChange = onOnlyAvailableChange,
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

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (onReset != null) {
                        OutlinedButton(
                            onClick = onReset,
                            modifier = Modifier
                                .weight(1f)
                                .height(StayEaseSpacing.buttonHeight),
                            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                            border = BorderStroke(1.dp, BorderLight),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                        ) {
                            Text(strings.reset, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onApply?.invoke()
                        },
                        modifier = Modifier
                            .weight(if (onReset != null) 1.4f else 1f)
                            .height(StayEaseSpacing.buttonHeight),
                        shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen,
                            contentColor = Color.White,
                        ),
                    ) {
                        Text(strings.showResults, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun FilterOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
        color = if (selected) SoftSage else AppSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) ForestGreen else BorderLight,
        ),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) OnSoftSage else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

// =============================================================================
// Date Picker & Supporting Badges / Photo Fallback
// =============================================================================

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
                },
            ) {
                Text("Select", fontWeight = FontWeight.SemiBold, color = ForestGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun StayTypeBadge(type: StayType, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = SoftSageLight,
    ) {
        Text(
            text = type.label,
            color = ForestGreen,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun StayPhotoImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackResId: Int = R.drawable.stay_lobby_reception,
) {
    when {
        model is Int && model != 0 -> {
            Image(
                painter = painterResource(id = model),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier,
            )
        }
        model is String && model.isNotBlank() -> {
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier,
            )
        }
        model is File && model.exists() -> {
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier,
            )
        }
        else -> {
            Image(
                painter = painterResource(id = fallbackResId),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier,
            )
        }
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
    val photoModel: Any? = photoUri?.takeIf { it.isNotBlank() } ?: photoResId.takeIf { it != 0 }
    if (photoModel == null) {
        Box(
            modifier = modifier.background(SoftSage),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = when (stayType) {
                    StayType.HOTEL -> Icons.Default.Hotel
                    StayType.GUESTHOUSE -> Icons.Default.Apartment
                    StayType.HOMESTAY -> Icons.Default.Cottage
                },
                contentDescription = title,
                tint = ForestGreen,
                modifier = Modifier.size(28.dp),
            )
        }
    } else {
        StayPhotoImage(
            model = photoModel,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    }
}

// =============================================================================
// 5-Destination Bottom Navigation Bar (Home, Explore, Favorites, Bookings, Profile)
// =============================================================================

enum class StayEaseBottomTab {
    HOME,
    EXPLORE,
    FAVORITES,
    BOOKINGS,
    PROFILE,
}

private data class BottomNavItem(
    val tab: StayEaseBottomTab,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun StayEaseBottomNavigationBar(
    selectedTab: StayEaseBottomTab,
    onTabSelected: (StayEaseBottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val items = remember(strings) {
        listOf(
            BottomNavItem(StayEaseBottomTab.HOME, strings.navHome, Icons.Outlined.Home),
            BottomNavItem(StayEaseBottomTab.EXPLORE, strings.navExplore, Icons.Outlined.Explore),
            BottomNavItem(StayEaseBottomTab.FAVORITES, strings.navFavorites, Icons.Outlined.FavoriteBorder),
            BottomNavItem(StayEaseBottomTab.BOOKINGS, strings.navBookings, Icons.AutoMirrored.Outlined.EventNote),
            BottomNavItem(StayEaseBottomTab.PROFILE, strings.navProfile, Icons.Outlined.PersonOutline),
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AppSurface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = BorderLight, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val isSelected = item.tab == selectedTab
                    val tint = if (isSelected) ForestGreen else TextSecondary

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onTabSelected(item.tab) }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(48.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(if (isSelected) SoftSage else Color.Transparent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = tint,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
