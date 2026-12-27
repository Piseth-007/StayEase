package com.example.stayease.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.stayease.R
import com.example.stayease.model.Listing
import com.example.stayease.model.RoomOption
import com.example.stayease.model.StayType
import com.example.stayease.model.User
import com.example.stayease.model.calculateNights
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.CancelledRed
import com.example.stayease.ui.theme.CancelledRedBg
import com.example.stayease.ui.theme.ConfirmedGreen
import com.example.stayease.ui.theme.CoralContainerLight
import com.example.stayease.ui.theme.InkPrimary
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.NavyContainerLight
import com.example.stayease.ui.theme.NavyPrimaryLight
import com.example.stayease.ui.theme.OnCoralContainerLight
import com.example.stayease.ui.theme.OnNavyContainerLight
import com.example.stayease.ui.theme.OutlineIvory
import com.example.stayease.ui.theme.StayCoral
import com.example.stayease.ui.theme.StayCoralDeep
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.StayNavy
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
    var arrivalWindow by rememberSaveable { mutableStateOf(ArrivalWindows.first()) }
    var specialRequests by rememberSaveable { mutableStateOf("") }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    val nights = calculateNights(checkIn, checkOut)
    val totalUsd = nights * room.pricePerNightUsd
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US) }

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

    fun submitGuestInfo() {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()
        val cleanPhone = phone.trim()

        when {
            cleanName.isBlank() -> {
                validationError = "Please enter the guest's full name."
                return
            }
            cleanEmail.isBlank() || !cleanEmail.contains("@") -> {
                validationError = "Please enter a valid email address for booking confirmation."
                return
            }
            cleanPhone.length < 7 -> {
                validationError = "Please enter a valid phone number so the host can reach you."
                return
            }
        }

        val combinedRequests = buildString {
            append("Arrival: $arrivalWindow")
            if (nationality.isNotBlank()) {
                append(" · Nationality: ${nationality.trim()}")
            }
            if (specialRequests.isNotBlank()) {
                append("\n${specialRequests.trim()}")
            }
        }

        onContinue(
            GuestBookingDetails(
                fullName = cleanName,
                email = cleanEmail,
                phone = cleanPhone,
                nationality = nationality.trim(),
                arrivalWindow = arrivalWindow,
                specialRequests = combinedRequests,
            )
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
            Surface(color = StayNavy) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                        )
                    }
                    Column {
                        Text(
                            text = "Guest Details",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = "Complete your info to reserve this room",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, OutlineIvory),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Total ($nights ${if (nights == 1) "night" else "nights"})",
                            fontSize = 12.sp,
                            color = InkSecondary,
                        )
                        Text(
                            text = "$$totalUsd USD",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StayNavy,
                        )
                    }

                    Button(
                        onClick = { submitGuestInfo() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StayCoral,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(52.dp),
                    ) {
                        Text(
                            text = "Continue to Review",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Booking Flow Step Indicator
            BookingStepIndicator(currentStep = 2)

            // 2. Selected Property & Room Summary Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, OutlineIvory),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NavyContainerLight),
                        ) {
                            AsyncImage(
                                model = room.primaryPhoto
                                    ?: listing.primaryPhoto
                                    ?: R.drawable.stay_room_city_view,
                                contentDescription = room.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CoralContainerLight,
                            ) {
                                Text(
                                    text = room.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnCoralContainerLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Text(
                                text = listing.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bed,
                                    contentDescription = null,
                                    tint = InkSecondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "${room.bedConfig} · ${room.sizeSqm} m² · $guests guests",
                                    fontSize = 12.sp,
                                    color = InkSecondary,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = OutlineIvory)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Check-in", fontSize = 11.sp, color = InkSecondary)
                            Text(
                                checkIn.format(dateFmt),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Check-out", fontSize = 11.sp, color = InkSecondary)
                            Text(
                                checkOut.format(dateFmt),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                            )
                        }
                    }
                }
            }

            // Validation Banner
            AnimatedVisibility(visible = validationError != null) {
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
                            text = validationError.orEmpty(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = CancelledRed,
                        )
                    }
                }
            }

            // 3. Guest Information Form Card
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
                            text = "Primary Guest Information",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                        Text(
                            text = "Booking confirmation will be sent to these details",
                            fontSize = 12.sp,
                            color = InkSecondary,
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
                                tint = StayNavy,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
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
                                tint = StayNavy,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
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
                                tint = StayNavy,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = nationality,
                        onValueChange = { nationality = it },
                        label = { Text("Country / Region") },
                        placeholder = { Text("Cambodia") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Public,
                                contentDescription = null,
                                tint = StayNavy,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // 4. Arrival Time & Special Requests Card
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
                            text = "Arrival & Special Requests",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                        Text(
                            text = "Optional preferences shared directly with ${listing.hostName}",
                            fontSize = 12.sp,
                            color = InkSecondary,
                        )
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ArrivalWindows.forEach { window ->
                            val selected = arrivalWindow == window
                            Surface(
                                onClick = { arrivalWindow = window },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) NavyContainerLight else BackgroundLight,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) NavyPrimaryLight else OutlineIvory,
                                ),
                            ) {
                                Text(
                                    text = window,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) OnNavyContainerLight else InkPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = specialRequests,
                        onValueChange = { specialRequests = it },
                        label = { Text("Special Requests (Optional)") },
                        placeholder = { Text("e.g. High floor, quiet room, airport pickup...") },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun BookingStepIndicator(currentStep: Int) {
    val steps = listOf(1 to "Room", 2 to "Guest Info", 3 to "Confirm")
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineIvory),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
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
                            isCompleted -> ConfirmedGreen
                            isActive -> StayCoral
                            else -> BackgroundLight
                        },
                        modifier = Modifier.size(22.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp),
                                )
                            } else {
                                Text(
                                    text = stepNumber.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) Color.White else InkSecondary,
                                )
                            }
                        }
                    }
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            isActive -> StayCoralDeep
                            isCompleted -> ConfirmedGreen
                            else -> InkSecondary
                        },
                    )
                }

                if (idx < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .height(1.5.dp)
                            .background(if (isCompleted) ConfirmedGreen else OutlineIvory)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 920)
@Composable
private fun GuestInfoScreenPreview() {
    val sampleRoom = RoomOption(
        id = "stay-pp-1-deluxe",
        name = "Deluxe River View King",
        bedConfig = "1 King Bed",
        maxGuests = 2,
        sizeSqm = 32,
        pricePerNightUsd = 58,
        photoResId = R.drawable.stay_room_city_view,
    )
    val sampleListing = Listing(
        id = "stay-pp-1",
        title = "Mekong Breeze Boutique Hotel",
        type = StayType.HOTEL,
        city = "Phnom Penh",
        address = "Sisowath Quay, Phnom Penh",
        latitude = 11.5681,
        longitude = 104.9317,
        pricePerNightUsd = 58,
        maxGuests = 4,
        rating = 4.8,
        description = "Sunlit riverfront boutique hotel.",
        amenities = listOf("Free Wi-Fi", "Rooftop Pool"),
        cancellationPolicy = "Free cancellation up to 24 hours before check-in.",
        photoUrls = listOf(R.drawable.stay_rooftop_pool),
        hostName = "Dara Hospitality Group",
        rooms = listOf(sampleRoom),
    )
    StayEaseTheme {
        GuestInfoScreen(
            listing = sampleListing,
            room = sampleRoom,
            checkIn = LocalDate.of(2026, 12, 29),
            checkOut = LocalDate.of(2026, 12, 31),
            guests = 2,
            currentUser = null,
            onBackClick = {},
            onContinue = {},
        )
    }
}
