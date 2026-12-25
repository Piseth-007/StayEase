package com.example.stayease.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.AppDatePickerDialog
import com.example.stayease.ui.components.FilterDialog
import com.example.stayease.ui.components.ListingCardItem
import com.example.stayease.ui.components.SearchHeaderCard
import com.example.stayease.ui.components.StayEaseTopHeader
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.ConfirmedGreen
import com.example.stayease.ui.theme.InkPrimary
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.StayEaseTheme

@Composable
fun SearchHomeScreen(
    viewModel: StayEaseViewModel,
    onListingClick: (Listing) -> Unit,
    onMyTripsClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val listings by viewModel.filteredListings.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()

    val cityQuery by viewModel.cityQuery.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val checkInDate by viewModel.checkInDate.collectAsStateWithLifecycle()
    val checkOutDate by viewModel.checkOutDate.collectAsStateWithLifecycle()
    val guestsCount by viewModel.guestsCount.collectAsStateWithLifecycle()
    val selectedTypes by viewModel.selectedTypes.collectAsStateWithLifecycle()
    val maxPriceUsd by viewModel.maxPriceUsd.collectAsStateWithLifecycle()
    val savedListingIds by viewModel.savedListingIds.collectAsStateWithLifecycle()

    var showCheckInDatePicker by remember { mutableStateOf(false) }
    var showCheckOutDatePicker by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }

    val activeTripsCount = bookings.count { it.status == BookingStatus.CONFIRMED }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
            StayEaseTopHeader(
                userName = currentUser?.name ?: "Cristaino",
                activeTripsCount = activeTripsCount,
                onTripsClick = onMyTripsClick,
                onSignOutClick = onSignOutClick,
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 104.dp),
        ) {
            // 1. Top Search & Filter Card Component
            item {
                SearchHeaderCard(
                    query = cityQuery,
                    onQueryChange = viewModel::onCityQueryChanged,
                    selectedCity = selectedCity,
                    onCitySelected = viewModel::onCityChipSelected,
                    checkInDate = checkInDate,
                    checkOutDate = checkOutDate,
                    onCheckInClick = { showCheckInDatePicker = true },
                    onCheckOutClick = { showCheckOutDatePicker = true },
                    guestsCount = guestsCount,
                    onIncrementGuests = viewModel::incrementGuests,
                    onDecrementGuests = viewModel::decrementGuests,
                    onFilterClick = { showFilterDialog = true },
                )
            }

            // 2. Results Header Section ("X available stays", "Dates verified")
            item {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "${listings.size} available stays",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                    )

                    Text(
                        text = "Dates verified",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ConfirmedGreen,
                    )
                }
            }

            // 3. Listings Items List
            if (listings.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No stays match your search criteria.\nTry searching another city or adjusting filters.",
                            color = InkSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            } else {
                items(
                    items = listings,
                    key = { it.id }
                ) { listing ->
                    ListingCardItem(
                        listing = listing,
                        onClick = { onListingClick(listing) },
                        isSaved = listing.id in savedListingIds,
                        onToggleSave = { viewModel.toggleSavedListing(listing.id) },
                    )
                }
            }
        }
    }

    // Dialogs
    if (showCheckInDatePicker) {
        AppDatePickerDialog(
            initialDate = checkInDate,
            onDateSelected = { date ->
                viewModel.onCheckInDateChanged(date)
            },
            onDismiss = { showCheckInDatePicker = false },
        )
    }

    if (showCheckOutDatePicker) {
        AppDatePickerDialog(
            initialDate = checkOutDate,
            onDateSelected = { date ->
                viewModel.onCheckOutDateChanged(date)
            },
            onDismiss = { showCheckOutDatePicker = false },
        )
    }

    if (showFilterDialog) {
        FilterDialog(
            selectedTypes = selectedTypes,
            onToggleType = viewModel::toggleStayType,
            maxPrice = maxPriceUsd,
            onPriceChange = viewModel::onMaxPriceChanged,
            onDismiss = { showFilterDialog = false },
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
fun SearchHomeScreenPreview() {
    StayEaseTheme {
        SearchHomeScreen(
            viewModel = viewModel(),
            onListingClick = {},
            onMyTripsClick = {},
            onSignOutClick = {},
        )
    }
}
