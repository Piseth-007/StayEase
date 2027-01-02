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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stayease.R
import com.example.stayease.model.Listing
import com.example.stayease.model.StayType
import com.example.stayease.preferences.LocalAppStrings
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.ListingCardItem
import com.example.stayease.ui.components.StayEaseScreenHeader
import com.example.stayease.ui.theme.AppBackground
import com.example.stayease.ui.theme.ForestGreen
import com.example.stayease.ui.theme.SoftSageLight
import com.example.stayease.ui.theme.StayEaseSpacing
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.TextPrimary
import com.example.stayease.ui.theme.TextSecondary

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
    val strings = LocalAppStrings.current
    val subtitle = when (savedListings.size) {
        0 -> strings.noSavedSubtitle
        1 -> if (strings.isKhmer) "បានរក្សាទុក 1 ទីតាំង" else "1 saved property"
        else -> if (strings.isKhmer) "បានរក្សាទុក ${savedListings.size} ទីតាំង" else "${savedListings.size} saved properties"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        topBar = {
            StayEaseScreenHeader(
                title = strings.favoritesTitle,
                subtitle = subtitle,
            )
        },
    ) { innerPadding ->
        if (savedListings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SoftSageLight,
                        modifier = Modifier.size(72.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = strings.favoritesEmptyTitle,
                                tint = ForestGreen,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                    Text(
                        text = strings.favoritesEmptyTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = strings.favoritesEmptySubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onExploreClick,
                        shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier.height(StayEaseSpacing.buttonHeight),
                    ) {
                        Text(
                            text = strings.exploreRooms,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = StayEaseSpacing.screenHorizontal,
                    end = StayEaseSpacing.screenHorizontal,
                    top = 16.dp,
                    bottom = 104.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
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

@Preview(showBackground = true, showSystemUi = true, name = "1. Favorites - Populated")
@Composable
private fun SavedStaysPopulatedPreview() {
    val samples = listOf(
        Listing(
            id = "s1",
            title = "BKK1 Courtyard Guesthouse",
            type = StayType.GUESTHOUSE,
            city = "Phnom Penh",
            address = "Street 306, Boeung Keng Kang 1, Phnom Penh",
            latitude = 11.5515,
            longitude = 104.9255,
            pricePerNightUsd = 32,
            maxGuests = 2,
            rating = 4.8,
            description = "Quiet sunlit room in BKK1.",
            amenities = listOf("Free Wi-Fi", "Work Desk"),
            cancellationPolicy = "Free cancellation up to 12h.",
            photoUrls = listOf(R.drawable.stay_room_city_view),
            isAvailable = true,
            hostName = "Kosal Residence",
            isFeatured = true,
            discountPercent = 15,
        ),
        Listing(
            id = "s2",
            title = "Mekong Breeze Boutique Hotel",
            type = StayType.HOTEL,
            city = "Phnom Penh",
            address = "Sisowath Quay, Daun Penh, Phnom Penh",
            latitude = 11.5681,
            longitude = 104.9317,
            pricePerNightUsd = 58,
            maxGuests = 4,
            rating = 4.9,
            description = "Riverfront boutique hotel.",
            amenities = listOf("Free Wi-Fi", "Rooftop Pool"),
            cancellationPolicy = "Free cancellation up to 24h.",
            photoUrls = listOf(R.drawable.stay_rooftop_pool),
            isAvailable = true,
            hostName = "Dara Hospitality",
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

@Preview(showBackground = true, showSystemUi = true, name = "2. Favorites - Empty")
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
