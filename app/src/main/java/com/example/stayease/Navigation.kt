package com.example.stayease

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.stayease.notifications.StayEaseNotificationHelper
import com.example.stayease.notifications.rememberNotificationPermissionController
import com.example.stayease.preferences.AppCurrency
import com.example.stayease.preferences.LocalAppCurrency
import com.example.stayease.preferences.LocalAppStrings
import com.example.stayease.preferences.stringsForLanguage
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.StayEaseBottomNavigationBar
import com.example.stayease.ui.components.StayEaseBottomTab
import com.example.stayease.ui.screens.AdminPanelScreen
import com.example.stayease.ui.screens.BookingConfirmScreen
import com.example.stayease.ui.screens.GuestInfoScreen
import com.example.stayease.ui.screens.ListingDetailScreen
import com.example.stayease.ui.screens.MyTripsScreen
import com.example.stayease.ui.screens.ProfileScreen
import com.example.stayease.ui.screens.SavedStaysScreen
import com.example.stayease.ui.screens.SearchHomeScreen
import com.example.stayease.ui.screens.SearchResultsScreen
import com.example.stayease.ui.screens.SignInScreen
import java.time.LocalDate

@Composable
fun StayEaseNavigation(
    modifier: Modifier = Modifier,
    viewModel: StayEaseViewModel = viewModel(),
    pendingNotificationDestination: String? = null,
    onNotificationDestinationHandled: () -> Unit = {},
) {
    val backStack = rememberNavBackStack(SearchHomeKey)
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val preferredCurrency by viewModel.preferredCurrency.collectAsStateWithLifecycle()
    val preferredLanguage by viewModel.preferredLanguage.collectAsStateWithLifecycle()
    val appCurrency = remember(preferredCurrency) { AppCurrency.fromOption(preferredCurrency) }
    val appStrings = remember(preferredLanguage) { stringsForLanguage(preferredLanguage) }
    val notificationPermission = rememberNotificationPermissionController()

    LaunchedEffect(Unit) {
        notificationPermission.requestInitialPromptIfNeeded()
    }

    fun popBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun replaceRoot(destination: NavKey) {
        backStack.clear()
        backStack.add(destination)
    }

    fun isSecondaryTabKey(key: NavKey): Boolean {
        return key is SearchResultsKey || key == SavedStaysKey || key == MyTripsKey || key == ProfileKey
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
            while (backStack.size > 1 && isSecondaryTabKey(backStack.last())) {
                backStack.removeAt(backStack.lastIndex)
            }
            backStack.add(target)
        }
    }

    /** Leaves a finished booking first, so Back never returns to it. */
    fun openMyTrips() {
        if (backStack.lastOrNull() is BookingConfirmKey) switchTab(SearchHomeKey)
        switchTab(MyTripsKey)
    }

    val currentKey = backStack.lastOrNull()

    LaunchedEffect(pendingNotificationDestination) {
        when (pendingNotificationDestination) {
            StayEaseNotificationHelper.DEST_BOOKINGS -> {
                openMyTrips()
                onNotificationDestinationHandled()
            }
            StayEaseNotificationHelper.DEST_HOME -> {
                switchTab(SearchHomeKey)
                onNotificationDestinationHandled()
            }
        }
    }
    val activeBottomTab = when (currentKey) {
        SearchHomeKey -> StayEaseBottomTab.HOME
        is SearchResultsKey -> StayEaseBottomTab.EXPLORE
        SavedStaysKey -> StayEaseBottomTab.FAVORITES
        MyTripsKey -> StayEaseBottomTab.BOOKINGS
        ProfileKey -> StayEaseBottomTab.PROFILE
        else -> null
    }

    CompositionLocalProvider(
        LocalAppCurrency provides appCurrency,
        LocalAppStrings provides appStrings,
    ) {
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
                entry<SignInKey> { key ->
                    SignInScreen(
                        repository = viewModel.repository,
                        onSignedIn = { user ->
                            when {
                                key.continueTo != null -> {
                                    popBack()
                                    backStack.add(key.continueTo)
                                }
                                user.role == UserRole.ADMIN -> replaceRoot(AdminPanelKey)
                                else -> replaceRoot(SearchHomeKey)
                            }
                        },
                        onContinueAsGuest = {
                            if (key.continueTo != null) popBack() else replaceRoot(SearchHomeKey)
                        },
                    )
                }

                entry<SearchHomeKey> {
                    SearchHomeScreen(
                        viewModel = viewModel,
                        onListingClick = { listing ->
                            backStack.add(ListingDetailKey(listingId = listing.id))
                        },
                        onOpenSearchResults = { section ->
                            switchTab(SearchResultsKey(section = section))
                        },
                        onMyTripsClick = {
                            switchTab(MyTripsKey)
                        },
                        onProfileClick = {
                            switchTab(ProfileKey)
                        },
                        isNotificationPermissionGranted = notificationPermission.isPermissionGranted,
                        onRequestNotificationPermission = notificationPermission.requestEnableFromUser,
                    )
                }

                entry<SearchResultsKey> { key ->
                    SearchResultsScreen(
                        viewModel = viewModel,
                        initialSection = key.section,
                        onBackClick = { switchTab(SearchHomeKey) },
                        onListingClick = { listing ->
                            backStack.add(ListingDetailKey(listingId = listing.id))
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
                            switchTab(SearchResultsKey(section = "ALL"))
                        },
                    )
                }

                entry<ListingDetailKey> { key ->
                    val allListings by viewModel.allListings.collectAsStateWithLifecycle()
                    val allBookings by viewModel.allBookings.collectAsStateWithLifecycle()
                    val savedIds by viewModel.savedListingIds.collectAsStateWithLifecycle()
                    val checkIn by viewModel.checkInDate.collectAsStateWithLifecycle()
                    val checkOut by viewModel.checkOutDate.collectAsStateWithLifecycle()
                    val guests by viewModel.guestsCount.collectAsStateWithLifecycle()
                    val listing = allListings.firstOrNull { it.id == key.listingId }
                        ?: viewModel.getListingById(key.listingId)

                    if (listing != null) {
                        val bookedRoomIds = remember(listing, allBookings, checkIn, checkOut) {
                            listing.effectiveRooms
                                .filter { room ->
                                    !viewModel.isRoomAvailable(
                                        listingId = listing.id,
                                        roomId = room.id,
                                        checkIn = checkIn,
                                        checkOut = checkOut,
                                    )
                                }
                                .map { it.id }
                                .toSet()
                        }

                        ListingDetailScreen(
                            listing = listing,
                            checkInDate = checkIn,
                            checkOutDate = checkOut,
                            guestsCount = guests,
                            isSaved = listing.id in savedIds,
                            bookedRoomIds = bookedRoomIds,
                            onToggleSave = { viewModel.toggleSavedListing(listing.id) },
                            onCheckInDateChanged = viewModel::onCheckInDateChanged,
                            onCheckOutDateChanged = viewModel::onCheckOutDateChanged,
                            onIncrementGuests = viewModel::incrementGuests,
                            onDecrementGuests = viewModel::decrementGuests,
                            onBackClick = { popBack() },
                            onAddReview = { stars, comment, onResult ->
                                viewModel.addReview(
                                    listingId = listing.id,
                                    rating = stars.toDouble(),
                                    comment = comment,
                                    onResult = onResult,
                                )
                            },
                            onSelectRoom = { room, hostQuestion ->
                                val guestInfo = GuestInfoKey(
                                    listingId = listing.id,
                                    roomId = room.id,
                                    checkInIso = checkIn.toString(),
                                    checkOutIso = checkOut.toString(),
                                    guests = guests,
                                    hostQuestion = hostQuestion,
                                )
                                // Bookings need an account, so ask before the form rather than after it.
                                backStack.add(
                                    if (currentUser == null) SignInKey(continueTo = guestInfo) else guestInfo
                                )
                            },
                        )
                    } else {
                        LaunchedEffect(key.listingId) {
                            popBack()
                        }
                    }
                }

                entry<GuestInfoKey> { key ->
                    val allListings by viewModel.allListings.collectAsStateWithLifecycle()
                    val listing = allListings.firstOrNull { it.id == key.listingId }
                        ?: viewModel.getListingById(key.listingId)
                    val room = listing?.effectiveRooms?.firstOrNull { it.id == key.roomId }
                        ?: listing?.availableRooms?.firstOrNull()

                    if (listing != null && room != null) {
                        GuestInfoScreen(
                            listing = listing,
                            room = room,
                            checkIn = LocalDate.parse(key.checkInIso),
                            checkOut = LocalDate.parse(key.checkOutIso),
                            guests = key.guests,
                            currentUser = currentUser,
                            initialSpecialRequests = key.hostQuestion,
                            onBackClick = { popBack() },
                            onContinue = { details ->
                                val combinedRequests = buildString {
                                    if (details.arrivalWindow.isNotBlank()) {
                                        append("Arrival: ${details.arrivalWindow}")
                                    }
                                    if (details.nationality.isNotBlank()) {
                                        if (isNotEmpty()) append(" · ")
                                        append("Nationality: ${details.nationality}")
                                    }
                                    if (details.specialRequests.isNotBlank()) {
                                        if (isNotEmpty()) append("\n")
                                        append(details.specialRequests)
                                    }
                                }
                                backStack.add(
                                    BookingConfirmKey(
                                        listingId = listing.id,
                                        roomId = room.id,
                                        roomName = room.name,
                                        roomPriceUsd = room.pricePerNightUsd,
                                        guestName = details.fullName,
                                        guestEmail = details.email,
                                        guestPhone = details.phone,
                                        specialRequests = combinedRequests,
                                        checkInIso = key.checkInIso,
                                        checkOutIso = key.checkOutIso,
                                        guests = key.guests,
                                    )
                                )
                            },
                        )
                    } else {
                        LaunchedEffect(key.listingId, key.roomId) {
                            popBack()
                        }
                    }
                }

                entry<BookingConfirmKey> { key ->
                    BookingConfirmScreen(
                        listingId = key.listingId,
                        roomId = key.roomId,
                        roomName = key.roomName,
                        roomPriceUsd = key.roomPriceUsd.takeIf { it > 0 },
                        guestName = key.guestName,
                        guestEmail = key.guestEmail,
                        guestPhone = key.guestPhone,
                        specialRequests = key.specialRequests,
                        checkIn = LocalDate.parse(key.checkInIso),
                        checkOut = LocalDate.parse(key.checkOutIso),
                        guests = key.guests,
                        viewModel = viewModel,
                        onBack = { popBack() },
                        onDone = {
                            switchTab(SearchHomeKey)
                        },
                        onViewTrips = { openMyTrips() },
                    )
                }

                entry<MyTripsKey> {
                    MyTripsScreen(
                        viewModel = viewModel,
                        onExploreClick = { switchTab(SearchResultsKey(section = "ALL")) },
                        onListingClick = { listingId ->
                            backStack.add(ListingDetailKey(listingId = listingId))
                        },
                    )
                }

                entry<ProfileKey> {
                    ProfileScreen(
                        viewModel = viewModel,
                        onBackClick = { switchTab(SearchHomeKey) },
                        onOpenAdminPanel = { replaceRoot(AdminPanelKey) },
                        onSignInClick = { backStack.add(SignInKey()) },
                        onSignOutClick = {
                            viewModel.signOut()
                            replaceRoot(SignInKey())
                        },
                        onMyTripsClick = { switchTab(MyTripsKey) },
                        onSavedStaysClick = { switchTab(SavedStaysKey) },
                        onExploreClick = { switchTab(SearchResultsKey(section = "ALL")) },
                        isNotificationPermissionGranted = notificationPermission.isPermissionGranted,
                        onRequestNotificationPermission = notificationPermission.requestEnableFromUser,
                    )
                }

                entry<AdminPanelKey> {
                    if (currentUser?.role == UserRole.ADMIN) {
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
                                replaceRoot(SignInKey())
                            },
                        )
                    } else {
                        LaunchedEffect(currentUser) {
                            replaceRoot(SignInKey())
                        }
                    }
                }
            },
        )

        if (activeBottomTab != null) {
            StayEaseBottomNavigationBar(
                selectedTab = activeBottomTab,
                onTabSelected = { tab ->
                    when (tab) {
                        StayEaseBottomTab.HOME -> switchTab(SearchHomeKey)
                        StayEaseBottomTab.EXPLORE -> switchTab(SearchResultsKey(section = "ALL"))
                        StayEaseBottomTab.FAVORITES -> switchTab(SavedStaysKey)
                        StayEaseBottomTab.BOOKINGS -> switchTab(MyTripsKey)
                        StayEaseBottomTab.PROFILE -> switchTab(ProfileKey)
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
    }
}
