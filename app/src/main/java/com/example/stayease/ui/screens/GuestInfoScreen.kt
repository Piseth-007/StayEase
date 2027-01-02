package com.example.stayease.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.stayease.R
import com.example.stayease.model.Listing
import com.example.stayease.model.RoomOption
import com.example.stayease.model.StayType
import com.example.stayease.model.User
import com.example.stayease.model.calculateNights
import com.example.stayease.preferences.LocalAppCurrency
import com.example.stayease.preferences.LocalAppStrings
import com.example.stayease.ui.components.FilterOptionChip
import com.example.stayease.ui.components.StayEaseScreenHeader
import com.example.stayease.ui.components.StayPhotoImage
import com.example.stayease.ui.theme.AppBackground
import com.example.stayease.ui.theme.AppSurface
import com.example.stayease.ui.theme.AppSurfaceSubtle
import com.example.stayease.ui.theme.BorderLight
import com.example.stayease.ui.theme.DividerLight
import com.example.stayease.ui.theme.ForestGreen
import com.example.stayease.ui.theme.SoftSage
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

data class GuestBookingDetails(
    val fullName: String,
    val email: String,
    val phone: String,
    val nationality: String,
    val arrivalWindow: String,
    val specialRequests: String,
)

private val ArrivalWindows = listOf(
    "14:00 – 16:00",
    "16:00 – 18:00",
    "18:00 – 20:00",
    "After 20:00",
)

// Same pattern and limits as isValidBooking() in firestore.rules, so bad input is caught here
// instead of being rejected at Confirm.
private val GuestEmailPattern = Regex("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")

/** Returns the message to show, or null when the (trimmed) details can be booked. */
internal fun guestDetailsError(details: GuestBookingDetails): String? = when {
    details.fullName.length < 2 -> "Please enter your full name."
    details.fullName.length > 100 -> "Please use a name of up to 100 characters."
    details.email.length > 254 || !GuestEmailPattern.matches(details.email) -> "Please enter a valid email address."
    details.phone.length !in 7..30 -> "Please enter a valid phone number."
    details.nationality.length > 60 -> "Please shorten the country or region."
    // The rules allow 1000, and the arrival time and nationality are added to the notes.
    details.specialRequests.length > 900 -> "Please keep your notes to 900 characters or fewer."
    else -> null
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuestInfoScreen(
    listing: Listing,
    room: RoomOption,
    checkIn: LocalDate,
    checkOut: LocalDate,
    guests: Int,
    currentUser: User?,
    onBackClick: () -> Unit,
    onContinue: (GuestBookingDetails) -> Unit,
    modifier: Modifier = Modifier,
    initialSpecialRequests: String = "",
) {
    var fullName by rememberSaveable(currentUser?.id) {
        mutableStateOf(currentUser?.name.orEmpty())
    }
    var email by rememberSaveable(currentUser?.id) {
        mutableStateOf(currentUser?.email.orEmpty())
    }
    var phone by rememberSaveable(currentUser?.id) {
        mutableStateOf(currentUser?.phone.orEmpty())
    }
    var nationality by rememberSaveable { mutableStateOf("Cambodia") }
    var selectedArrival by rememberSaveable { mutableStateOf(ArrivalWindows.first()) }
    var specialRequests by rememberSaveable { mutableStateOf(initialSpecialRequests) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val nights = calculateNights(checkIn, checkOut)
    val totalUsd = nights * room.pricePerNightUsd
    val dateFmt = remember { DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.US) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ForestGreen,
        unfocusedBorderColor = BorderLight,
        focusedLabelColor = ForestGreen,
        unfocusedLabelColor = TextSecondary,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = ForestGreen,
        focusedContainerColor = AppSurface,
        unfocusedContainerColor = AppSurface,
    )

    fun submit() {
        val details = GuestBookingDetails(
            fullName = fullName.trim(),
            email = email.trim(),
            phone = phone.trim(),
            nationality = nationality.trim(),
            arrivalWindow = selectedArrival,
            specialRequests = specialRequests.trim(),
        )
        validationError = guestDetailsError(details)
        if (validationError == null) onContinue(details)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        topBar = {
            StayEaseScreenHeader(
                title = "Guest Details",
                subtitle = "Step 2 of 3",
                onBackClick = onBackClick,
            )
        },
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            val currency = LocalAppCurrency.current
                            val strings = LocalAppStrings.current
                            Text(
                                text = "${strings.nightsText(nights)} · ${strings.guestsText(guests)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                            Text(
                                text = currency.formatTotal(totalUsd),
                                style = MaterialTheme.typography.titleLarge,
                                color = ForestGreen,
                            )
                        }

                        Button(
                            onClick = ::submit,
                            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreen,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            modifier = Modifier.height(StayEaseSpacing.buttonHeight),
                        ) {
                            Text(
                                text = LocalAppStrings.current.reviewBookingTitle,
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
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(StayEaseSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Clean 3-Step Indicator
            BookingStepIndicator(currentStep = 2)

            // 2. Selected Property & Room Summary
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StayPhotoImage(
                            model = room.primaryPhoto ?: listing.primaryPhoto,
                            contentDescription = room.name,
                            contentScale = ContentScale.Crop,
                            fallbackResId = R.drawable.stay_room_city_view,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppSurfaceSubtle),
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = room.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = ForestGreen,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = listing.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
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
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "${room.bedConfig} · ${room.sizeSqm} m²",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = DividerLight)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Check-in", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = checkIn.format(dateFmt),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text("Check-out", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = checkOut.format(dateFmt),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                            )
                        }
                    }
                }
            }

            // Validation Error Banner
            AnimatedVisibility(visible = validationError != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    color = StatusRejectedBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = StatusRejectedText,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = validationError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = StatusRejectedText,
                        )
                    }
                }
            }

            // 3. Tenant / Guest Contact Form
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Tenant contact information",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Used for your booking confirmation and check-in coordination.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        validationError = null
                    },
                    label = { Text("Full Name *") },
                    placeholder = { Text("e.g. Sokha Chan") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        validationError = null
                    },
                    label = { Text("Email Address *") },
                    placeholder = { Text("you@example.com") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        validationError = null
                    },
                    label = { Text("Phone Number *") },
                    placeholder = { Text("+855 12 345 678") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Phone,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = nationality,
                    onValueChange = {
                        nationality = it
                        validationError = null
                    },
                    label = { Text("Country / Region") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Public,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            HorizontalDivider(color = DividerLight)

            // 4. Arrival Time & Special Requests
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Estimated arrival time",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ArrivalWindows.forEach { window ->
                        FilterOptionChip(
                            label = window,
                            selected = selectedArrival == window,
                            onClick = { selectedArrival = window },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = specialRequests,
                    onValueChange = {
                        specialRequests = it
                        validationError = null
                    },
                    label = { Text("Notes for host (optional)") },
                    placeholder = { Text("e.g. Quiet room, late check-in...") },
                    minLines = 2,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
internal fun BookingStepIndicator(currentStep: Int) {
    val steps = listOf(1 to "Room", 2 to "Details", 3 to "Confirm")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        steps.forEachIndexed { idx, (stepNumber, label) ->
            val isCompleted = stepNumber < currentStep
            val isActive = stepNumber == currentStep
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        isCompleted -> ForestGreen
                        isActive -> ForestGreen
                        else -> SoftSage
                    },
                    modifier = Modifier.size(22.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp),
                            )
                        } else {
                            Text(
                                text = stepNumber.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isActive) Color.White else ForestGreen,
                            )
                        }
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                    color = when {
                        isActive -> TextPrimary
                        isCompleted -> StatusConfirmedText
                        else -> TextSecondary
                    },
                )
            }

            if (idx < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                        .height(1.dp)
                        .background(if (isCompleted) ForestGreen else BorderLight),
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 920)
@Composable
private fun GuestInfoScreenPreview() {
    val sampleRoom = RoomOption(
        id = "stay-pp-1-deluxe",
        name = "Courtyard Studio Queen",
        bedConfig = "1 Queen Bed",
        maxGuests = 2,
        sizeSqm = 28,
        pricePerNightUsd = 32,
        photoResId = R.drawable.stay_room_city_view,
    )
    val sampleListing = Listing(
        id = "stay-pp-2",
        title = "BKK1 Courtyard Guesthouse",
        type = StayType.GUESTHOUSE,
        city = "Phnom Penh",
        address = "Street 306, Boeung Keng Kang 1, Phnom Penh",
        latitude = 11.5515,
        longitude = 104.9255,
        pricePerNightUsd = 32,
        maxGuests = 2,
        rating = 4.8,
        description = "Quiet leafy guesthouse in BKK1.",
        amenities = listOf("Free Wi-Fi", "Work Desk"),
        cancellationPolicy = "Free cancellation up to 12h.",
        photoUrls = listOf(R.drawable.stay_room_city_view),
        hostName = "Kosal Residence",
        rooms = listOf(sampleRoom),
    )
    StayEaseTheme {
        GuestInfoScreen(
            listing = sampleListing,
            room = sampleRoom,
            checkIn = LocalDate.of(2027, 1, 2),
            checkOut = LocalDate.of(2027, 1, 5),
            guests = 2,
            currentUser = null,
            onBackClick = {},
            onContinue = {},
        )
    }
}
