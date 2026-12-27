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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.stayease.model.Listing
import com.example.stayease.model.StayType
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.ListingCardItem
import com.example.stayease.ui.components.StayEaseScreenHeader
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.CoralContainerLight
import com.example.stayease.ui.theme.InkPrimary
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.NavyPrimaryLight
import com.example.stayease.ui.theme.StayCoral
import com.example.stayease.ui.theme.StayEaseTheme

@Composable
fun SavedStaysScreen(
    viewModel: StayEaseViewModel,
    onListingClick: (Listing) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val savedListings by viewModel.savedListings.collectAsStateWithLifecycle()

    SavedStaysContent(
        savedListings = savedListings,
        onListingClick = onListingClick,
        onToggleSave = viewModel::toggleSavedListing,
        onExploreClick = onExploreClick,
        modifier = modifier,
    )
}

@Composable
private fun SavedStaysContent(
    savedListings: List<Listing>,
    onListingClick: (Listing) -> Unit,
    onToggleSave: (String) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
            StayEaseScreenHeader(
                title = "Saved Stays",
                onBackClick = onExploreClick,
            )
        },
    ) { innerPadding ->
        if (savedListings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CoralContainerLight,
                        modifier = Modifier.size(88.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = "No saved stays",
                                tint = StayCoral,
                                modifier = Modifier.size(44.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No saved stays yet",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap the heart icon on any hotel, homestay, or guesthouse to save it here for later.",
                        fontSize = 14.sp,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onExploreClick,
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
                    items = savedListings,
                    key = { it.id },
                ) { listing ->
                    ListingCardItem(
                        listing = listing,
                        onClick = { onListingClick(listing) },
                        isSaved = true,
                        onToggleSave = { onToggleSave(listing.id) },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "1. Saved Stays - Populated")
@Composable
private fun SavedStaysPopulatedPreview() {
    val samples = listOf(
        Listing(
            id = "s1",
            title = "Mekong Breeze Boutique Hotel",
            type = StayType.HOTEL,
            city = "Phnom Penh",
            address = "Sisowath Quay, Phnom Penh",
            latitude = 11.5681,
            longitude = 104.9317,
            pricePerNightUsd = 58,
            maxGuests = 4,
            rating = 4.8,
            description = "Boutique hotel overlooking the riverfront.",
            amenities = listOf("Free Wi-Fi", "Rooftop Pool"),
            cancellationPolicy = "Free cancellation up to 24h.",
            photoUrls = listOf(R.drawable.stay_rooftop_pool),
            isAvailable = true,
            hostName = "Dara Hospitality Group",
            isFeatured = true,
            discountPercent = 20,
        ),
        Listing(
            id = "s2",
            title = "Angkor Lotus Garden Homestay",
            type = StayType.HOMESTAY,
            city = "Siem Reap",
            address = "Wat Bo Village, Siem Reap",
            latitude = 13.3633,
            longitude = 103.8564,
            pricePerNightUsd = 26,
            maxGuests = 4,
            rating = 4.9,
            description = "Warm Khmer wooden homestay with tropical garden.",
            amenities = listOf("Free Wi-Fi", "Breakfast Included"),
            cancellationPolicy = "Free cancellation up to 24h.",
            photoUrls = listOf(R.drawable.stay_room_wood_headboard),
            isAvailable = true,
            hostName = "Sophea & Family",
            isFeatured = true,
        ),
    )
    StayEaseTheme {
        SavedStaysContent(
            savedListings = samples,
            onListingClick = {},
            onToggleSave = {},
            onExploreClick = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "2. Saved Stays - Empty")
@Composable
private fun SavedStaysEmptyPreview() {
    StayEaseTheme {
        SavedStaysContent(
            savedListings = emptyList(),
            onListingClick = {},
            onToggleSave = {},
            onExploreClick = {},
        )
    }
}
