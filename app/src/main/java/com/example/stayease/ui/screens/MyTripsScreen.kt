package com.example.stayease.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stayease.R
import com.example.stayease.model.Booking
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.StayType
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.BookingCardItem
import com.example.stayease.ui.components.StayEaseScreenHeader
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.CancelledRed
import com.example.stayease.ui.theme.InkPrimary
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.NavyContainerLight
import com.example.stayease.ui.theme.NavyPrimaryLight
import com.example.stayease.ui.theme.StayEaseTheme
import java.time.LocalDate

@Composable
fun MyTripsScreen(
    viewModel: StayEaseViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()

    MyTripsContent(
        bookings = bookings,
        onCancelBooking = viewModel::cancelBooking,
        onBackClick = onBackClick,
        modifier = modifier,
    )
}

@Composable
private fun MyTripsContent(
    bookings: List<Booking>,
    onCancelBooking: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var bookingToCancel by remember { mutableStateOf<Booking?>(null) }

    bookingToCancel?.let { booking ->
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Confirm cancellation",
                    tint = CancelledRed,
                    modifier = Modifier.size(28.dp),
                )
            },
            title = {
                Text(
                    text = "Cancel Booking?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to cancel your booking at ${booking.listingTitle} (Ref: ${booking.referenceCode})? This action cannot be undone.",
                    fontSize = 14.sp,
                    color = InkSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelBooking(booking.id)
                        bookingToCancel = null
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CancelledRed),
                ) {
                    Text(
                        text = "Yes, Cancel",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { bookingToCancel = null },
                ) {
                    Text(
                        text = "Keep Booking",
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimaryLight,
                    )
                }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
            StayEaseScreenHeader(
                title = "My Trips",
                onBackClick = onBackClick,
            )
        },
    ) { innerPadding ->
        if (bookings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = NavyContainerLight,
                        modifier = Modifier.size(88.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Luggage,
                                contentDescription = "No Trips",
                                tint = NavyPrimaryLight,
                                modifier = Modifier.size(44.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No trips booked yet",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Search for hotels, homestays, or guesthouses across Cambodia and make your instant booking today!",
                        fontSize = 14.sp,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onBackClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimaryLight),
                    ) {
                        Text(
                            text = "Explore Stays",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
            ) {
                items(
                    items = bookings,
                    key = { it.id },
                ) { booking ->
                    BookingCardItem(
                        booking = booking,
                        onCancelClick = {
                            bookingToCancel = booking
                        },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "1. My Trips - Populated")
@Composable
private fun MyTripsPopulatedPreview() {
    val sampleBookings = listOf(
        Booking(
            id = "b1",
            referenceCode = "SE-8824KP",
            listingId = "stay-pp-1",
            listingTitle = "Mekong Breeze Boutique Hotel",
            listingCity = "Phnom Penh",
            listingPhotoUrl = R.drawable.stay_rooftop_pool,
            listingType = StayType.HOTEL,
            roomId = "stay-pp-1-deluxe",
            roomName = "Deluxe River View King",
            userId = "u1",
            guestName = "Sokha Chan",
            guestEmail = "sokha@stayease.kh",
            guestPhone = "+855 12 345 678",
            checkInDate = LocalDate.of(2027, 1, 6),
            checkOutDate = LocalDate.of(2027, 1, 9),
            guestsCount = 2,
            pricePerNightUsd = 58,
            totalNights = 3,
            totalPriceUsd = 174,
            status = BookingStatus.CONFIRMED,
            createdAtLabel = "27 Dec 2026",
        ),
        Booking(
            id = "b2",
            referenceCode = "SE-4190SR",
            listingId = "stay-sr-1",
            listingTitle = "Angkor Lotus Garden Homestay",
            listingCity = "Siem Reap",
            listingPhotoUrl = R.drawable.stay_room_wood_headboard,
            listingType = StayType.HOMESTAY,
            roomId = "stay-sr-1-garden",
            roomName = "Garden View Wooden Suite",
            userId = "u1",
            guestName = "Sokha Chan",
            guestEmail = "sokha@stayease.kh",
            checkInDate = LocalDate.of(2027, 1, 15),
            checkOutDate = LocalDate.of(2027, 1, 17),
            guestsCount = 2,
            pricePerNightUsd = 26,
            totalNights = 2,
            totalPriceUsd = 52,
            status = BookingStatus.CANCELLED,
            createdAtLabel = "25 Dec 2026",
        ),
    )
    StayEaseTheme {
        MyTripsContent(
            bookings = sampleBookings,
            onCancelBooking = {},
            onBackClick = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "2. My Trips - Empty")
@Composable
private fun MyTripsEmptyPreview() {
    StayEaseTheme {
        MyTripsContent(
            bookings = emptyList(),
            onCancelBooking = {},
            onBackClick = {},
        )
    }
}
