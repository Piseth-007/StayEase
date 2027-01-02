package com.example.stayease.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stayease.R
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.model.StayType
import com.example.stayease.notifications.NotificationsOffBanner
import com.example.stayease.preferences.LocalAppCurrency
import com.example.stayease.preferences.LocalAppStrings
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.FilterDialog
import com.example.stayease.ui.components.FilterOptionChip
import com.example.stayease.ui.components.ListingCardItem
import com.example.stayease.ui.components.StayEaseTopHeader
import com.example.stayease.ui.components.StayPhotoImage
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
import com.example.stayease.ui.theme.StayEaseSpacing
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.TextPrimary
import com.example.stayease.ui.theme.TextSecondary
import com.example.stayease.ui.theme.WarmOrange
import com.example.stayease.ui.theme.WarmOrangeSoft
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CambodiaLocationOptions = listOf(
    "All" to "All Locations",
    "Phnom Penh" to "Phnom Penh",
    "Boeung Keng Kang" to "Boeung Keng Kang (BKK)",
    "Daun Penh" to "Daun Penh, Phnom Penh",
    "Toul Kork" to "Toul Kork, Phnom Penh",
    "Chamkar Mon" to "Chamkar Mon, Phnom Penh",
    "Sen Sok" to "Sen Sok, Phnom Penh",
    "Russey Keo" to "Russey Keo, Phnom Penh",
    "Siem Reap" to "Siem Reap",
    "Kampot" to "Kampot",
    "Kep" to "Kep",
)

@Composable
fun SearchHomeScreen(
    viewModel: StayEaseViewModel,
    onListingClick: (Listing) -> Unit,
    onOpenSearchResults: (section: String) -> Unit,
    onMyTripsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    isNotificationPermissionGranted: Boolean = true,
    onRequestNotificationPermission: () -> Unit = {},
) {
    val allListings by viewModel.allListings.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val cityQuery by viewModel.cityQuery.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val selectedTypes by viewModel.selectedTypes.collectAsStateWithLifecycle()
    val minPriceUsd by viewModel.minPriceUsd.collectAsStateWithLifecycle()
    val maxPriceUsd by viewModel.maxPriceUsd.collectAsStateWithLifecycle()
    val selectedAmenities by viewModel.selectedAmenities.collectAsStateWithLifecycle()
    val onlyAvailable by viewModel.onlyAvailable.collectAsStateWithLifecycle()
    val savedListingIds by viewModel.savedListingIds.collectAsStateWithLifecycle()

    SearchHomeScreenContent(
        userName = currentUser?.name ?: "Guest",
        isSignedIn = currentUser != null,
        allListings = allListings,
        activeBookingSummary = bookings.firstOrNull { it.status == BookingStatus.CONFIRMED }?.let { b ->
            val fmt = DateTimeFormatter.ofPattern("dd MMM", Locale.US)
            "${b.listingTitle} · ${b.checkInDate.format(fmt)} – ${b.checkOutDate.format(fmt)}"
        },
        cityQuery = cityQuery,
        selectedCity = selectedCity,
        selectedTypes = selectedTypes,
        minPriceUsd = minPriceUsd,
        maxPriceUsd = maxPriceUsd,
        selectedAmenities = selectedAmenities,
        onlyAvailable = onlyAvailable,
        savedListingIds = savedListingIds,
        onCityQueryChanged = viewModel::onCityQueryChanged,
        onCitySelected = viewModel::onCitySelected,
        onToggleStayType = viewModel::toggleStayType,
        onMinPriceChanged = viewModel::onMinPriceChanged,
        onMaxPriceChanged = viewModel::onMaxPriceChanged,
        onToggleAmenity = viewModel::toggleAmenityFilter,
        onOnlyAvailableChanged = viewModel::onOnlyAvailableChanged,
        onResetFilters = viewModel::resetSearchFilters,
        onToggleSavedListing = viewModel::toggleSavedListing,
        onListingClick = onListingClick,
        onOpenSearchResults = onOpenSearchResults,
        onMyTripsClick = onMyTripsClick,
        onProfileClick = onProfileClick,
        isNotificationPermissionGranted = isNotificationPermissionGranted,
        onRequestNotificationPermission = onRequestNotificationPermission,
        modifier = modifier,
    )
}

@Composable
private fun SearchHomeScreenContent(
    userName: String,
    isSignedIn: Boolean,
    allListings: List<Listing>,
    activeBookingSummary: String?,
    cityQuery: String,
    selectedCity: String,
    selectedTypes: Set<StayType>,
    minPriceUsd: Int,
    maxPriceUsd: Int,
    selectedAmenities: Set<String>,
    onlyAvailable: Boolean,
    savedListingIds: Set<String>,
    onCityQueryChanged: (String) -> Unit,
    onCitySelected: (String) -> Unit,
    onToggleStayType: (StayType) -> Unit,
    onMinPriceChanged: (Int) -> Unit,
    onMaxPriceChanged: (Int) -> Unit,
    onToggleAmenity: (String) -> Unit,
    onOnlyAvailableChanged: (Boolean) -> Unit,
    onResetFilters: () -> Unit,
    onToggleSavedListing: (String) -> Unit,
    onListingClick: (Listing) -> Unit,
    onOpenSearchResults: (section: String) -> Unit,
    onMyTripsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    isNotificationPermissionGranted: Boolean = true,
    onRequestNotificationPermission: () -> Unit = {},
) {
    val currency = LocalAppCurrency.current
    val strings = LocalAppStrings.current
    val focusManager = LocalFocusManager.current
    var showFilterDialog by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var notificationsRead by rememberSaveable { mutableStateOf(false) }
    var activeCategory by rememberSaveable { mutableStateOf<StayType?>(null) }

    val availableListings = remember(allListings, selectedCity, activeCategory) {
        allListings.filter { listing ->
            val matchesLocation = selectedCity == "All" ||
                listing.city.contains(selectedCity, ignoreCase = true) ||
                listing.address.contains(selectedCity, ignoreCase = true)
            val matchesCategory = activeCategory == null || listing.type == activeCategory
            listing.isAvailable && matchesLocation && matchesCategory
        }
    }

    val featuredRooms = remember(availableListings) {
        val featured = availableListings.filter { it.isFeatured }.sortedByDescending { it.rating }
        featured.ifEmpty { availableListings.sortedByDescending { it.rating }.take(4) }
    }

    val recommendedRooms = remember(availableListings) {
        availableListings
            .sortedWith(compareByDescending<Listing> { it.rating }.thenBy { it.pricePerNightUsd })
            .take(3)
    }

    val recentlyAddedRooms = remember(availableListings) {
        val fresh = availableListings.filter { it.isNew }
        fresh.ifEmpty { availableListings.reversed().take(4) }
    }

    val notifications = remember(allListings, activeBookingSummary) {
        buildList {
            if (!activeBookingSummary.isNullOrBlank()) {
                add(
                    HomeNotificationItem(
                        id = "notif-booking",
                        title = "Upcoming booking",
                        message = activeBookingSummary,
                        timeLabel = "Active",
                        isHighlight = false,
                        listing = null,
                    )
                )
            }
            allListings.firstOrNull { it.isAvailable && it.isPromotion }?.let { promo ->
                add(
                    HomeNotificationItem(
                        id = "notif-promo-${promo.id}",
                        title = "${promo.discountPercent}% seasonal offer",
                        message = "${promo.title} in ${promo.city} — from ${currency.formatNightly(promo.pricePerNightUsd)} ${strings.perNight}.",
                        timeLabel = "Offer",
                        isHighlight = true,
                        listing = promo,
                    )
                )
            }
            allListings.firstOrNull { it.isAvailable && it.isNew }?.let { fresh ->
                add(
                    HomeNotificationItem(
                        id = "notif-new-${fresh.id}",
                        title = "Recently listed",
                        message = "${fresh.title} in ${fresh.city} is now open for booking.",
                        timeLabel = "New",
                        isHighlight = false,
                        listing = fresh,
                    )
                )
            }
        }
    }

    val unreadCount = if (notificationsRead) 0 else notifications.size
    val activeFilterCount = selectedTypes.size +
        selectedAmenities.size +
        (if (maxPriceUsd < 300 || minPriceUsd > 0) 1 else 0) +
        (if (!onlyAvailable) 1 else 0)
    val selectedLocationLabel = CambodiaLocationOptions
        .firstOrNull { it.first.equals(selectedCity, ignoreCase = true) }
        ?.second
        ?: selectedCity

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        topBar = {
            StayEaseTopHeader(
                userName = userName,
                greetingText = strings.greetingFindRoom,
                unreadNotificationsCount = unreadCount,
                onNotificationsClick = { showNotificationsDialog = true },
                onProfileClick = onProfileClick,
                isSignedIn = isSignedIn,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(StayEaseSpacing.sectionGap),
        ) {
            // 1. Location Selector + Search Bar + Category Filters
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = StayEaseSpacing.screenHorizontal),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (!isNotificationPermissionGranted) {
                        NotificationsOffBanner(
                            onTurnOnClick = onRequestNotificationPermission,
                            title = strings.notificationsOffTitle,
                            message = strings.notificationsOffHomeMessage,
                        )
                    }

                    // Location Selector Row
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showLocationDialog = true }
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = "Select location",
                            tint = ForestGreen,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = selectedLocationLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Change location",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    // Search Bar + Restrained Filter Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(StayEaseSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = cityQuery,
                            onValueChange = onCityQueryChanged,
                            modifier = Modifier.weight(1f),
                            placeholder = {
                                Text(
                                    text = strings.searchPlaceholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = "Search",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            trailingIcon = if (cityQuery.isNotBlank()) {
                                {
                                    IconButton(
                                        onClick = {
                                            focusManager.clearFocus()
                                            onCitySelected("All")
                                            onOpenSearchResults("ALL")
                                        },
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Search",
                                            tint = ForestGreen,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            } else {
                                null
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    focusManager.clearFocus()
                                    if (cityQuery.isNotBlank()) onCitySelected("All")
                                    onOpenSearchResults("ALL")
                                },
                            ),
                            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ForestGreen,
                                unfocusedBorderColor = BorderLight,
                                focusedContainerColor = AppSurface,
                                unfocusedContainerColor = AppSurface,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = ForestGreen,
                            ),
                        )

                        Surface(
                            onClick = { showFilterDialog = true },
                            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                            color = if (activeFilterCount > 0) SoftSage else AppSurface,
                            border = BorderStroke(
                                1.dp,
                                if (activeFilterCount > 0) ForestGreen else BorderLight,
                            ),
                            modifier = Modifier.size(54.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = "Filter rooms",
                                    tint = if (activeFilterCount > 0) ForestGreen else TextPrimary,
                                    modifier = Modifier.size(21.dp),
                                )
                                if (activeFilterCount > 0) {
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
                    }

                    // Room Category Filter Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(StayEaseSpacing.sm),
                    ) {
                        FilterOptionChip(
                            label = strings.all,
                            selected = activeCategory == null,
                            onClick = { activeCategory = null },
                        )
                        StayType.entries.forEach { type ->
                            FilterOptionChip(
                                label = type.label,
                                selected = activeCategory == type,
                                onClick = {
                                    activeCategory = if (activeCategory == type) null else type
                                },
                            )
                        }
                    }
                }
            }

            if (availableListings.isEmpty()) {
                item {
                    HomeEmptyDiscoveryState(
                        locationLabel = selectedLocationLabel,
                        hasFilter = selectedCity != "All" || activeCategory != null,
                        onReset = {
                            activeCategory = null
                            onCitySelected("All")
                            onResetFilters()
                        },
                        onExploreAll = {
                            activeCategory = null
                            onResetFilters()
                            onOpenSearchResults("ALL")
                        },
                    )
                }
            } else {
                // 2. Featured Properties (Horizontal Photo-First Carousel)
                if (featuredRooms.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HomeSectionHeader(
                                title = strings.featuredProperties,
                                actionLabel = strings.seeAll,
                                onActionClick = { onOpenSearchResults("FEATURED") },
                            )

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = StayEaseSpacing.screenHorizontal),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                items(featuredRooms, key = { "featured-${it.id}" }) { listing ->
                                    FeaturedPropertyCard(
                                        listing = listing,
                                        isSaved = listing.id in savedListingIds,
                                        onToggleSave = { onToggleSavedListing(listing.id) },
                                        onClick = { onListingClick(listing) },
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Recommended Rooms (Editorial Full-Width Cards)
                if (recommendedRooms.isNotEmpty()) {
                    item {
                        HomeSectionHeader(
                            title = strings.recommendedForYou,
                            actionLabel = strings.navExplore,
                            onActionClick = { onOpenSearchResults("ALL") },
                        )
                    }

                    items(recommendedRooms, key = { "rec-${it.id}" }) { listing ->
                        ListingCardItem(
                            listing = listing,
                            isSaved = listing.id in savedListingIds,
                            onToggleSave = { onToggleSavedListing(listing.id) },
                            onClick = { onListingClick(listing) },
                            modifier = Modifier.padding(horizontal = StayEaseSpacing.screenHorizontal),
                        )
                    }
                }

                // 4. Recently Added (Compact List Layout for Visual Variety)
                if (recentlyAddedRooms.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HomeSectionHeader(
                                title = strings.recentlyAdded,
                                actionLabel = strings.seeAll,
                                onActionClick = { onOpenSearchResults("NEW") },
                            )

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = StayEaseSpacing.screenHorizontal),
                                shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
                                color = AppSurface,
                                border = BorderStroke(1.dp, BorderLight),
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    recentlyAddedRooms.forEachIndexed { index, listing ->
                                        RecentlyAddedRow(
                                            listing = listing,
                                            isSaved = listing.id in savedListingIds,
                                            onToggleSave = { onToggleSavedListing(listing.id) },
                                            onClick = { onListingClick(listing) },
                                        )
                                        if (index < recentlyAddedRooms.lastIndex) {
                                            HorizontalDivider(
                                                color = DividerLight,
                                                modifier = Modifier.padding(horizontal = StayEaseSpacing.md),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        LocationPickerDialog(
            selectedLocation = selectedCity,
            onSelectLocation = { loc ->
                onCitySelected(loc)
                showLocationDialog = false
            },
            onDismiss = { showLocationDialog = false },
        )
    }

    if (showFilterDialog) {
        FilterDialog(
            selectedTypes = selectedTypes,
            onToggleType = onToggleStayType,
            minPrice = minPriceUsd,
            onMinPriceChange = onMinPriceChanged,
            maxPrice = maxPriceUsd,
            onPriceChange = onMaxPriceChanged,
            selectedAmenities = selectedAmenities,
            onToggleAmenity = onToggleAmenity,
            onlyAvailable = onlyAvailable,
            onOnlyAvailableChange = onOnlyAvailableChanged,
            onReset = onResetFilters,
            onDismiss = { showFilterDialog = false },
            onApply = { onOpenSearchResults("ALL") },
        )
    }

    if (showNotificationsDialog) {
        HomeNotificationsDialog(
            notifications = notifications,
            isAllRead = notificationsRead,
            isNotificationPermissionGranted = isNotificationPermissionGranted,
            onTurnOnNotifications = {
                showNotificationsDialog = false
                onRequestNotificationPermission()
            },
            onMarkAllRead = { notificationsRead = true },
            onNotificationClick = { item ->
                notificationsRead = true
                showNotificationsDialog = false
                if (item.listing != null) {
                    onListingClick(item.listing)
                } else {
                    onMyTripsClick()
                }
            },
            onDismiss = { showNotificationsDialog = false },
        )
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    actionLabel: String,
    onActionClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StayEaseSpacing.screenHorizontal),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = ForestGreen,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onActionClick)
                .padding(horizontal = 6.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun FeaturedPropertyCard(
    listing: Listing,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
) {
    val startingPrice = listing.availableRooms.minOfOrNull { it.pricePerNightUsd }
        ?: listing.pricePerNightUsd

    Surface(
        modifier = Modifier
            .width(268.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
        color = AppSurface,
        border = BorderStroke(1.dp, BorderLight),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .background(AppSurfaceSubtle),
            ) {
                StayPhotoImage(
                    model = listing.primaryPhoto,
                    contentDescription = listing.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                if (listing.isPromotion) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = WarmOrangeSoft,
                    ) {
                        Text(
                            text = "${listing.discountPercent}% off",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OnWarmOrangeSoft,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                Surface(
                    onClick = onToggleSave,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(36.dp),
                    shape = CircleShape,
                    color = AppSurface.copy(alpha = 0.92f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isSaved) "Remove from favorites" else "Save property",
                            tint = if (isSaved) WarmOrange else TextPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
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
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = WarmOrange,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f", listing.rating),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                        )
                    }
                }

                Text(
                    text = "${listing.city} · ${listing.type.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val currency = LocalAppCurrency.current
                    val strings = LocalAppStrings.current
                    if (listing.isPromotion) {
                        Text(
                            text = currency.formatNightly(listing.originalPriceUsd),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            textDecoration = TextDecoration.LineThrough,
                        )
                    }
                    Text(
                        text = currency.formatNightly(startingPrice),
                        style = MaterialTheme.typography.titleSmall,
                        color = ForestGreen,
                    )
                    Text(
                        text = strings.perNight,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentlyAddedRow(
    listing: Listing,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
) {
    val startingPrice = listing.availableRooms.minOfOrNull { it.pricePerNightUsd }
        ?: listing.pricePerNightUsd

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(StayEaseSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StayPhotoImage(
            model = listing.primaryPhoto,
            contentDescription = listing.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AppSurfaceSubtle),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = listing.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${listing.city} · Up to ${listing.maxGuests} guests",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    val currency = LocalAppCurrency.current
                    val strings = LocalAppStrings.current
                    Text(
                        text = currency.formatNightly(startingPrice),
                        style = MaterialTheme.typography.titleSmall,
                        color = ForestGreen,
                    )
                    Text(
                        text = strings.perNight,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = WarmOrange,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f", listing.rating),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                    )
                }
            }
        }

        IconButton(onClick = onToggleSave) {
            Icon(
                imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (isSaved) "Remove from favorites" else "Save property",
                tint = if (isSaved) WarmOrange else TextSecondary,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

@Composable
private fun HomeEmptyDiscoveryState(
    locationLabel: String,
    hasFilter: Boolean,
    onReset: () -> Unit,
    onExploreAll: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = SoftSageLight,
            modifier = Modifier.size(64.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Text(
            text = if (hasFilter) "No rooms in $locationLabel" else "No properties listed yet",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
        )
        Text(
            text = if (hasFilter) {
                "Try another area or category to browse available rooms across Cambodia."
            } else {
                "Check back soon or browse Explore as new properties become available."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = if (hasFilter) onReset else onExploreAll,
            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen,
                contentColor = Color.White,
            ),
            modifier = Modifier.height(StayEaseSpacing.buttonHeight),
        ) {
            Text(
                text = if (hasFilter) "Show all locations" else "Browse Explore",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun LocationPickerDialog(
    selectedLocation: String,
    onSelectLocation: (String) -> Unit,
    onDismiss: () -> Unit,
) {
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
                    .padding(vertical = 16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Choose location",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                        )
                    }
                }
                HorizontalDivider(color = DividerLight)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                ) {
                    items(CambodiaLocationOptions, key = { it.first }) { (key, label) ->
                        val isSelected = selectedLocation.equals(key, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLocation(key) }
                                .background(if (isSelected) SoftSageLight else Color.Transparent)
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) OnSoftSage else TextPrimary,
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = ForestGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class HomeNotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeLabel: String,
    val isHighlight: Boolean,
    val listing: Listing?,
)

@Composable
private fun HomeNotificationsDialog(
    notifications: List<HomeNotificationItem>,
    isAllRead: Boolean,
    isNotificationPermissionGranted: Boolean,
    onTurnOnNotifications: () -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (HomeNotificationItem) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = AppSurface,
            border = BorderStroke(1.dp, BorderLight),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!isAllRead && notifications.isNotEmpty()) {
                            TextButton(onClick = onMarkAllRead) {
                                Text(
                                    text = "Mark read",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestGreen,
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close",
                                tint = TextSecondary,
                            )
                        }
                    }
                }

                HorizontalDivider(color = DividerLight)

                if (!isNotificationPermissionGranted) {
                    NotificationsOffBanner(
                        onTurnOnClick = onTurnOnNotifications,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                    HorizontalDivider(color = DividerLight)
                }

                if (notifications.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = "You're all caught up",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        notifications.forEachIndexed { idx, item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNotificationClick(item) }
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (item.isHighlight) OnWarmOrangeSoft else TextPrimary,
                                    )
                                    Text(
                                        text = item.timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                }
                                Text(
                                    text = item.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                            if (idx < notifications.lastIndex) {
                                HorizontalDivider(
                                    color = DividerLight,
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 960)
@Composable
fun SearchHomeScreenPreview() {
    val sampleListings = listOf(
        Listing(
            id = "p1",
            title = "BKK1 Courtyard Studio",
            type = StayType.GUESTHOUSE,
            city = "Phnom Penh",
            address = "Street 306, Boeung Keng Kang 1, Phnom Penh",
            latitude = 11.5515,
            longitude = 104.9255,
            pricePerNightUsd = 32,
            maxGuests = 2,
            rating = 4.8,
            description = "Quiet sunlit room in BKK1 near cafes and coworking.",
            amenities = listOf("Free Wi-Fi", "Work Desk", "Air Conditioning"),
            cancellationPolicy = "Free cancellation up to 24h.",
            photoUrls = listOf(R.drawable.stay_room_city_view),
            isAvailable = true,
            hostName = "Kosal Residence",
            isFeatured = true,
            discountPercent = 15,
        ),
        Listing(
            id = "p2",
            title = "Mekong Breeze Boutique",
            type = StayType.HOTEL,
            city = "Phnom Penh",
            address = "Sisowath Quay, Daun Penh, Phnom Penh",
            latitude = 11.5681,
            longitude = 104.9317,
            pricePerNightUsd = 58,
            maxGuests = 4,
            rating = 4.9,
            description = "Sunlit riverfront stay in Daun Penh.",
            amenities = listOf("Free Wi-Fi", "Rooftop Pool"),
            cancellationPolicy = "Free cancellation up to 24h.",
            photoUrls = listOf(R.drawable.stay_rooftop_pool),
            isAvailable = true,
            hostName = "Dara Hospitality",
            isFeatured = true,
            isNew = true,
        ),
    )

    StayEaseTheme {
        SearchHomeScreenContent(
            userName = "Sokha Chan",
            isSignedIn = true,
            allListings = sampleListings,
            activeBookingSummary = "BKK1 Courtyard Studio · ${LocalDate.now().plusDays(2)}",
            cityQuery = "",
            selectedCity = "All",
            selectedTypes = emptySet(),
            minPriceUsd = 0,
            maxPriceUsd = 300,
            selectedAmenities = emptySet(),
            onlyAvailable = true,
            savedListingIds = setOf("p1"),
            onCityQueryChanged = {},
            onCitySelected = {},
            onToggleStayType = {},
            onMinPriceChanged = {},
            onMaxPriceChanged = {},
            onToggleAmenity = {},
            onOnlyAvailableChanged = {},
            onResetFilters = {},
            onToggleSavedListing = {},
            onListingClick = {},
            onOpenSearchResults = {},
            onMyTripsClick = {},
            onProfileClick = {},
        )
    }
}
