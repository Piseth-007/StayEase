package com.rupp.stayease

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rupp.stayease.ui.StayEaseViewModel
import com.rupp.stayease.ui.screens.ListingDetailScreen
import com.rupp.stayease.ui.screens.MyTripsScreen
import com.rupp.stayease.ui.screens.SearchHomeScreen

@Composable
fun StayEaseAppNavigation(
    viewModel: StayEaseViewModel = viewModel(),
) {
    var currentScreen by remember { mutableStateOf(NavigationKeys.SEARCH_HOME) }
    var selectedListingId by remember { mutableStateOf<String?>(null) }

    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
        when (screen) {
            NavigationKeys.SEARCH_HOME -> {
                SearchHomeScreen(
                    viewModel = viewModel,
                    onListingClick = { listing ->
                        selectedListingId = listing.id
                        currentScreen = NavigationKeys.LISTING_DETAIL
                    },
                    onMyTripsClick = {
                        currentScreen = NavigationKeys.MY_TRIPS
                    },
                    onSignOutClick = {
                        viewModel.signOut()
                    },
                )
            }
            NavigationKeys.MY_TRIPS -> {
                MyTripsScreen(
                    viewModel = viewModel,
                    onBackClick = {
                        currentScreen = NavigationKeys.SEARCH_HOME
                    },
                )
            }
            NavigationKeys.LISTING_DETAIL -> {
                selectedListingId?.let { id ->
                    ListingDetailScreen(
                        viewModel = viewModel,
                        listingId = id,
                        onBackClick = {
                            currentScreen = NavigationKeys.SEARCH_HOME
                        },
                        onBookingSuccess = { _ ->
                            currentScreen = NavigationKeys.MY_TRIPS
                        },
                    )
                }
            }
        }
    }
}
