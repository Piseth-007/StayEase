package com.example.stayease

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.stayease.model.UserRole
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.StayEaseBottomTab
import com.example.stayease.ui.components.StayEaseFloatingBottomBar
import com.example.stayease.ui.screens.AdminPanelScreen
import com.example.stayease.ui.screens.BookingConfirmScreen
import com.example.stayease.ui.screens.ListingDetailScreen
import com.example.stayease.ui.screens.MyTripsScreen
import com.example.stayease.ui.screens.ProfileScreen
import com.example.stayease.ui.screens.SavedStaysScreen
import com.example.stayease.ui.screens.SearchHomeScreen
import com.example.stayease.ui.screens.SignInScreen
import java.time.LocalDate

@Composable
fun StayEaseNavigation(
    modifier: Modifier = Modifier,
    viewModel: StayEaseViewModel = viewModel(),
) {
    val backStack = rememberNavBackStack(SearchHomeKey)
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    fun popBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun replaceRoot(destination: NavKey) {
        backStack.clear()
        backStack.add(destination)
    }

    fun switchTab(target: NavKey) {
        if (backStack.lastOrNull() == target) return
        if (target == SearchHomeKey) {
            while (backStack.size > 1 && backStack.last() != SearchHomeKey) {
                backStack.removeAt(backStack.lastIndex)
            }
            if (backStack.lastOrNull() != SearchHomeKey) {
                backStack.add(SearchHomeKey)
            }
        } else {
            val secondaryTabs = setOf<NavKey>(SavedStaysKey, MyTripsKey, ProfileKey)
            while (backStack.size > 1 && backStack.last() in secondaryTabs) {
                backStack.removeAt(backStack.lastIndex)
            }
            backStack.add(target)
        }
    }

    val currentKey = backStack.lastOrNull()
    val activeBottomTab = when (currentKey) {
        SearchHomeKey -> StayEaseBottomTab.SEARCH
        SavedStaysKey -> StayEaseBottomTab.SAVED
        MyTripsKey -> StayEaseBottomTab.BOOKINGS
        ProfileKey -> StayEaseBottomTab.ACCOUNT
        else -> null
    }

    Box(modifier = modifier.fillMaxSize()) {
        NavDisplay(
            modifier = Modifier.fillMaxSize(),
            backStack = backStack,
            onBack = { popBack() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<SignInKey> {
                    SignInScreen(
                        repository = viewModel.repository,
                        onSignedIn = { user ->
                            val destination = if (user.role == UserRole.ADMIN) {
                                AdminPanelKey
                            } else {
                                SearchHomeKey
                            }
                            replaceRoot(destination)
                        },
                    )
                }

                entry<SearchHomeKey> {
                    SearchHomeScreen(
                        viewModel = viewModel,
                        onListingClick = { listing ->
                            backStack.add(ListingDetailKey(listingId = listing.id))
                        },
                        onMyTripsClick = {
                            switchTab(MyTripsKey)
                        },
                        onSignOutClick = {
                            viewModel.signOut()
                            replaceRoot(SignInKey)
                        },
                    )
                }

                entry<SavedStaysKey> {
                    SavedStaysScreen(
                        viewModel = viewModel,
                        onListingClick = { listing ->
                            backStack.add(ListingDetailKey(listingId = listing.id))
                        },
                        onExploreClick = {
                            switchTab(SearchHomeKey)
                        },
                    )
                }

                entry<ListingDetailKey> { key ->
                    val allListings by viewModel.allListings.collectAsStateWithLifecycle()
                    val listing = allListings.firstOrNull { it.id == key.listingId }
                        ?: viewModel.getListingById(key.listingId)
                    if (listing != null) {
                        ListingDetailScreen(
                            listing = listing,
                            onBackClick = { popBack() },
                            onAddReview = { stars, comment ->
                                viewModel.addReview(
                                    listingId = listing.id,
                                    rating = stars.toDouble(),
                                    comment = comment,
                                )
                            },
                            onBookNowClick = {
                                backStack.add(
                                    BookingConfirmKey(
                                        listingId = listing.id,
                                        checkInIso = viewModel.checkInDate.value.toString(),
                                        checkOutIso = viewModel.checkOutDate.value.toString(),
                                        guests = viewModel.guestsCount.value,
                                    )
                                )
                            },
                        )
                    } else {
                        LaunchedEffect(key.listingId) {
                            popBack()
                        }
                    }
                }

                entry<BookingConfirmKey> { key ->
                    BookingConfirmScreen(
                        listingId = key.listingId,
                        checkIn = LocalDate.parse(key.checkInIso),
                        checkOut = LocalDate.parse(key.checkOutIso),
                        guests = key.guests,
                        viewModel = viewModel,
                        onBack = { popBack() },
                        onViewTrips = {
                            while (backStack.size > 1 && backStack.last() != SearchHomeKey) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                            if (backStack.lastOrNull() != MyTripsKey) {
                                backStack.add(MyTripsKey)
                            }
                        },
                    )
                }

                entry<MyTripsKey> {
                    MyTripsScreen(
                        viewModel = viewModel,
                        onBackClick = { switchTab(SearchHomeKey) },
                    )
                }

                entry<ProfileKey> {
                    ProfileScreen(
                        viewModel = viewModel,
                        onBackClick = { switchTab(SearchHomeKey) },
                        onOpenAdminPanel = { replaceRoot(AdminPanelKey) },
                        onSignInClick = { replaceRoot(SignInKey) },
                        onSignOutClick = {
                            viewModel.signOut()
                            replaceRoot(SignInKey)
                        },
                        onMyTripsClick = { switchTab(MyTripsKey) },
                        onSavedStaysClick = { switchTab(SavedStaysKey) },
                        onExploreClick = { switchTab(SearchHomeKey) },
                    )
                }

                entry<AdminPanelKey> {
                    AdminPanelScreen(
                        viewModel = viewModel,
                        onBrowseAsTraveller = {
                            backStack.add(SearchHomeKey)
                        },
                        onPreviewListing = { listing ->
                            backStack.add(ListingDetailKey(listingId = listing.id))
                        },
                        onSignOut = {
                            viewModel.signOut()
                            replaceRoot(SignInKey)
                        },
                    )
                }
            },
        )

        if (activeBottomTab != null) {
            StayEaseFloatingBottomBar(
                selectedTab = activeBottomTab,
                isSignedIn = currentUser != null,
                onTabSelected = { tab ->
                    when (tab) {
                        StayEaseBottomTab.SEARCH -> switchTab(SearchHomeKey)
                        StayEaseBottomTab.SAVED -> switchTab(SavedStaysKey)
                        StayEaseBottomTab.BOOKINGS -> switchTab(MyTripsKey)
                        StayEaseBottomTab.ACCOUNT -> {
                            if (currentUser != null) {
                                switchTab(ProfileKey)
                            } else {
                                replaceRoot(SignInKey)
                            }
                        }
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}
