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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.stayease.R
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.FilterDialog
import com.example.stayease.ui.components.StayEaseTopHeader
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.ConfirmedGreen
import com.example.stayease.ui.theme.ConfirmedGreenBg
import com.example.stayease.ui.theme.CoralContainerLight
import com.example.stayease.ui.theme.InkPrimary
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.NavyContainerLight
import com.example.stayease.ui.theme.NavyPrimaryLight
import com.example.stayease.ui.theme.OnCoralContainerLight
import com.example.stayease.ui.theme.OnNavyContainerLight
import com.example.stayease.ui.theme.OutlineIvory
import com.example.stayease.ui.theme.StarGold
import com.example.stayease.ui.theme.StayCoral
import com.example.stayease.ui.theme.StayCoralDeep
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.StayNavy
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SearchHomeScreen(
    viewModel: StayEaseViewModel,
    onListingClick: (Listing) -> Unit,
    onOpenSearchResults: (section: String) -> Unit,
    onMyTripsClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allListings by viewModel.allListings.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()

    val cityQuery by viewModel.cityQuery.collectAsStateWithLifecycle()
    val checkInDate by viewModel.checkInDate.collectAsStateWithLifecycle()
    val checkOutDate by viewModel.checkOutDate.collectAsStateWithLifecycle()
    val guestsCount by viewModel.guestsCount.collectAsStateWithLifecycle()
    val selectedTypes by viewModel.selectedTypes.collectAsStateWithLifecycle()
    val maxPriceUsd by viewModel.maxPriceUsd.collectAsStateWithLifecycle()
    val savedListingIds by viewModel.savedListingIds.collectAsStateWithLifecycle()

    SearchHomeContent(
        userName = currentUser?.name ?: "Traveller",
        isSignedIn = currentUser != null,
        activeTripsCount = bookings.count { it.status == BookingStatus.CONFIRMED },
        allListings = allListings,
        savedListingIds = savedListingIds,
        cityQuery = cityQuery,
        checkInDate = checkInDate,
        checkOutDate = checkOutDate,
        guestsCount = guestsCount,
        selectedTypes = selectedTypes,
        maxPriceUsd = maxPriceUsd,
        onCityQueryChanged = viewModel::onCityQueryChanged,
        onCitySelected = viewModel::onCityChipSelected,
        onToggleStayType = viewModel::toggleStayType,
        onMaxPriceChanged = viewModel::onMaxPriceChanged,
        onResetFilters = viewModel::resetSearchFilters,
        onToggleSavedListing = viewModel::toggleSavedListing,
        onListingClick = onListingClick,
        onOpenSearchResults = onOpenSearchResults,
        onMyTripsClick = onMyTripsClick,
        onSignOutClick = onSignOutClick,
        modifier = modifier,
    )
}

@Composable
private fun SearchHomeContent(
    userName: String,
    isSignedIn: Boolean,
    activeTripsCount: Int,
    allListings: List<Listing>,
    savedListingIds: Set<String>,
    cityQuery: String,
    checkInDate: java.time.LocalDate,
    checkOutDate: java.time.LocalDate,
    guestsCount: Int,
    selectedTypes: Set<com.example.stayease.model.StayType>,
    maxPriceUsd: Int,
    onCityQueryChanged: (String) -> Unit,
    onCitySelected: (String) -> Unit,
    onToggleStayType: (com.example.stayease.model.StayType) -> Unit,
    onMaxPriceChanged: (Int) -> Unit,
    onResetFilters: () -> Unit,
    onToggleSavedListing: (String) -> Unit,
    onListingClick: (Listing) -> Unit,
    onOpenSearchResults: (section: String) -> Unit,
    onMyTripsClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showFilterDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var notificationsRead by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd MMM", Locale.US) }

    val availableListings = remember(allListings) {
        allListings.filter { it.isAvailable }
    }
    val promotionRooms = remember(availableListings) {
        availableListings.filter { it.isPromotion }.sortedByDescending { it.discountPercent }
    }
    val featuredRooms = remember(availableListings) {
        availableListings
            .filter { it.isFeatured || it.rating >= 4.8 }
            .sortedByDescending { it.rating }
    }
    val newRooms = remember(availableListings) {
        availableListings.filter { it.isNew }
    }

    val notifications = remember(activeTripsCount, promotionRooms, newRooms) {
        buildList {
            if (activeTripsCount > 0) {
                add(
                    HomeNotificationItem(
                        id = "notif-trips",
                        title = "Upcoming Booking Confirmed",
                        message = "You have $activeTripsCount confirmed ${if (activeTripsCount == 1) "stay" else "stays"} ready for check-in.",
                        timeLabel = "Today",
                        isPromo = false,
                        listing = null,
                    )
                )
            }
            promotionRooms.firstOrNull()?.let { promo ->
                add(
                    HomeNotificationItem(
                        id = "notif-promo-${promo.id}",
                        title = "Flash Deal: -${promo.discountPercent}% OFF",
                        message = "Save on ${promo.title} in ${promo.city} — now $${promo.pricePerNightUsd}/night.",
                        timeLabel = "2h ago",
                        isPromo = true,
                        listing = promo,
                    )
                )
            }
            newRooms.firstOrNull()?.let { fresh ->
                add(
                    HomeNotificationItem(
                        id = "notif-new-${fresh.id}",
                        title = "New Stay Added",
                        message = "Explore ${fresh.title} in ${fresh.city}, newly listed on Stayease.",
                        timeLabel = "Yesterday",
                        isPromo = false,
                        listing = fresh,
                    )
                )
            }
        }
    }

    val unreadCount = if (notificationsRead) 0 else notifications.size
    val destinations = listOf("Phnom Penh", "Siem Reap", "Kampot", "Kep")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
            StayEaseTopHeader(
                userName = userName,
                unreadNotificationsCount = unreadCount,
                onNotificationsClick = { showNotificationsDialog = true },
                onSignOutClick = onSignOutClick,
                isSignedIn = isSignedIn,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // 1. Clean Compact Search & Filter Bar -> Navigates to Search Results
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = cityQuery,
                            onValueChange = onCityQueryChanged,
                            modifier = Modifier.weight(1f),
                            placeholder = {
                                Text(
                                    text = "Where are you staying?",
                                    color = InkSecondary,
                                    fontSize = 14.sp,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = StayNavy,
                                )
                            },
                            trailingIcon = if (cityQuery.isNotBlank()) {
                                {
                                    Surface(
                                        onClick = {
                                            focusManager.clearFocus()
                                            onCitySelected("All")
                                            onOpenSearchResults("ALL")
                                        },
                                        shape = CircleShape,
                                        color = StayNavy,
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .size(32.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Go to search results",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            } else {
                                null
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    focusManager.clearFocus()
                                    onCitySelected("All")
                                    onOpenSearchResults("ALL")
                                },
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyPrimaryLight,
                                unfocusedBorderColor = OutlineIvory,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedTextColor = InkPrimary,
                                unfocusedTextColor = InkPrimary,
                                cursorColor = NavyPrimaryLight,
                            ),
                        )

                        Surface(
                            onClick = {
                                focusManager.clearFocus()
                                showFilterDialog = true
                            },
                            modifier = Modifier.size(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = StayCoral,
                            shadowElevation = 2.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Filter stays",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    // Quick Dates & Destination Shortcuts -> Goes straight to Search Detail
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { onOpenSearchResults("ALL") },
                            shape = RoundedCornerShape(999.dp),
                            color = NavyContainerLight,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = StayNavy,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "${checkInDate.format(dateFmt)}–${checkOutDate.format(dateFmt)} · $guestsCount guests",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnNavyContainerLight,
                                )
                            }
                        }

                        destinations.forEach { city ->
                            Surface(
                                onClick = {
                                    focusManager.clearFocus()
                                    onCitySelected(city)
                                    onOpenSearchResults("ALL")
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, OutlineIvory),
                            ) {
                                Text(
                                    text = city,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = InkPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 2. Special Promotions Carousel
            if (promotionRooms.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HomeSectionHeader(
                            title = "Special Promotions",
                            subtitle = "Limited-time offers on top stays",
                            icon = Icons.Default.LocalOffer,
                            iconTint = StayCoral,
                            onSeeAllClick = {
                                onResetFilters()
                                onOpenSearchResults("PROMO")
                            },
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(promotionRooms, key = { "promo-${it.id}" }) { listing ->
                                HomeShowcaseRoomCard(
                                    listing = listing,
                                    badgeText = "-${listing.discountPercent}% OFF",
                                    badgeBg = StayCoral,
                                    badgeFg = Color.White,
                                    showOriginalPrice = true,
                                    isSaved = listing.id in savedListingIds,
                                    onToggleSave = { onToggleSavedListing(listing.id) },
                                    onClick = { onListingClick(listing) },
                                    cardWidthDp = 264,
                                )
                            }
                        }
                    }
                }
            }

            // 3. Featured / Important Rooms Carousel
            if (featuredRooms.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HomeSectionHeader(
                            title = "Featured Stays",
                            subtitle = "Highest-rated picks across Cambodia",
                            icon = Icons.Default.WorkspacePremium,
                            iconTint = StayNavy,
                            onSeeAllClick = {
                                onResetFilters()
                                onOpenSearchResults("FEATURED")
                            },
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(featuredRooms, key = { "featured-${it.id}" }) { listing ->
                                HomeShowcaseRoomCard(
                                    listing = listing,
                                    badgeText = "Featured",
                                    badgeBg = StayNavy,
                                    badgeFg = Color.White,
                                    showOriginalPrice = false,
                                    isSaved = listing.id in savedListingIds,
                                    onToggleSave = { onToggleSavedListing(listing.id) },
                                    onClick = { onListingClick(listing) },
                                    cardWidthDp = 248,
                                )
                            }
                        }
                    }
                }
            }

            // 4. New Rooms Section (Compact Editorial Rows)
            if (newRooms.isNotEmpty()) {
                item {
                    HomeSectionHeader(
                        title = "New Rooms",
                        subtitle = "Freshly added boutique stays",
                        icon = Icons.Default.NewReleases,
                        iconTint = ConfirmedGreen,
                        onSeeAllClick = {
                            onResetFilters()
                            onOpenSearchResults("NEW")
                        },
                    )
                }

                items(newRooms, key = { "new-${it.id}" }) { listing ->
                    NewRoomCompactCard(
                        listing = listing,
                        isSaved = listing.id in savedListingIds,
                        onToggleSave = { onToggleSavedListing(listing.id) },
                        onClick = { onListingClick(listing) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }

    if (showFilterDialog) {
        FilterDialog(
            selectedTypes = selectedTypes,
            onToggleType = onToggleStayType,
            maxPrice = maxPriceUsd,
            onPriceChange = onMaxPriceChanged,
            onDismiss = { showFilterDialog = false },
            onApply = { onOpenSearchResults("ALL") },
        )
    }

    if (showNotificationsDialog) {
        HomeNotificationsDialog(
            notifications = notifications,
            isAllRead = notificationsRead,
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

private data class HomeNotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeLabel: String,
    val isPromo: Boolean,
    val listing: Listing?,
)

@Composable
private fun HomeNotificationsDialog(
    notifications: List<HomeNotificationItem>,
    isAllRead: Boolean,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (HomeNotificationItem) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            border = BorderStroke(1.dp, OutlineIvory),
            shadowElevation = 6.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = StayCoral,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Notifications",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!isAllRead && notifications.isNotEmpty()) {
                            TextButton(onClick = onMarkAllRead) {
                                Text(
                                    text = "Mark read",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StayCoralDeep,
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close notifications",
                                tint = InkSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                HorizontalDivider(color = OutlineIvory)

                if (notifications.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = "No notifications yet",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary,
                        )
                        Text(
                            text = "Booking confirmations and room deals will appear here.",
                            fontSize = 12.sp,
                            color = InkSecondary,
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        notifications.forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (!isAllRead) CoralContainerLight.copy(alpha = 0.25f) else Color.Transparent
                                    )
                                    .clickable { onNotificationClick(item) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (item.isPromo) CoralContainerLight else ConfirmedGreenBg,
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (item.isPromo) {
                                                Icons.Default.LocalOffer
                                            } else {
                                                Icons.Default.CheckCircle
                                            },
                                            contentDescription = null,
                                            tint = if (item.isPromo) StayCoral else ConfirmedGreen,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = item.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = item.timeLabel,
                                            fontSize = 11.sp,
                                            color = InkSecondary,
                                        )
                                    }
                                    Text(
                                        text = item.message,
                                        fontSize = 12.sp,
                                        color = InkSecondary,
                                        lineHeight = 17.sp,
                                    )
                                }
                            }
                            if (index < notifications.lastIndex) {
                                HorizontalDivider(
                                    color = OutlineIvory,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onSeeAllClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = iconTint.copy(alpha = 0.12f),
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = InkSecondary,
                )
            }
        }

        Text(
            text = "See all",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = StayCoralDeep,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onSeeAllClick)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun HomeShowcaseRoomCard(
    listing: Listing,
    badgeText: String,
    badgeBg: Color,
    badgeFg: Color,
    showOriginalPrice: Boolean,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    cardWidthDp: Int,
) {
    Card(
        modifier = Modifier
            .width(cardWidthDp.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, OutlineIvory),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
            ) {
                AsyncImage(
                    model = listing.primaryPhoto ?: R.drawable.stay_lobby_reception,
                    contentDescription = listing.title,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Black.copy(alpha = 0.32f),
                                )
                            )
                        )
                )

                Surface(
                    modifier = Modifier
                        .padding(10.dp)
                        .align(Alignment.TopStart),
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg,
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }

                Surface(
                    onClick = onToggleSave,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(32.dp)
                        .align(Alignment.TopEnd),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isSaved) "Remove from saved" else "Save stay",
                            tint = if (isSaved) StayCoral else InkPrimary,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = listing.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", listing.rating),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = InkSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${listing.city} · ${listing.type.label}",
                        fontSize = 12.sp,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (showOriginalPrice && listing.isPromotion) {
                        Text(
                            text = "$${listing.originalPriceUsd}",
                            fontSize = 13.sp,
                            color = InkSecondary,
                            textDecoration = TextDecoration.LineThrough,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }
                    Text(
                        text = "$${listing.pricePerNightUsd}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (showOriginalPrice) StayCoralDeep else StayNavy,
                    )
                    Text(
                        text = "/ night",
                        fontSize = 12.sp,
                        color = InkSecondary,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NewRoomCompactCard(
    listing: Listing,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineIvory),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(12.dp)),
            ) {
                AsyncImage(
                    model = listing.primaryPhoto ?: R.drawable.stay_lobby_reception,
                    contentDescription = listing.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Surface(
                    modifier = Modifier
                        .padding(5.dp)
                        .align(Alignment.TopStart),
                    shape = RoundedCornerShape(6.dp),
                    color = ConfirmedGreenBg,
                ) {
                    Text(
                        text = "NEW",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ConfirmedGreen,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = NavyContainerLight,
                    ) {
                        Text(
                            text = listing.type.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnNavyContainerLight,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", listing.rating),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                    }
                }

                Text(
                    text = listing.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = "${listing.city} · Up to ${listing.maxGuests} guests",
                    fontSize = 12.sp,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "$${listing.pricePerNightUsd}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StayNavy,
                        )
                        Text(
                            text = "/ night",
                            fontSize = 11.sp,
                            color = InkSecondary,
                            modifier = Modifier.padding(bottom = 1.dp),
                        )
                        if (listing.isPromotion) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CoralContainerLight,
                            ) {
                                Text(
                                    text = "-${listing.discountPercent}%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnCoralContainerLight,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }

                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isSaved) "Remove from saved" else "Save stay",
                        tint = if (isSaved) StayCoral else InkSecondary,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(onClick = onToggleSave),
                    )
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
            title = "Mekong Breeze Boutique Hotel",
            type = com.example.stayease.model.StayType.HOTEL,
            city = "Phnom Penh",
            address = "Sisowath Quay, Phnom Penh",
            latitude = 11.5681,
            longitude = 104.9317,
            pricePerNightUsd = 58,
            maxGuests = 4,
            rating = 4.8,
            description = "Sunlit riverfront boutique hotel.",
            amenities = listOf("Free Wi-Fi", "Rooftop Pool"),
            cancellationPolicy = "Free cancellation up to 24h.",
            photoUrls = listOf(R.drawable.stay_rooftop_pool),
            isAvailable = true,
            hostName = "Dara Hospitality",
            isFeatured = true,
            discountPercent = 20,
        ),
        Listing(
            id = "p2",
            title = "Angkor Lotus Garden Homestay",
            type = com.example.stayease.model.StayType.HOMESTAY,
            city = "Siem Reap",
            address = "Wat Bo Village, Siem Reap",
            latitude = 13.3588,
            longitude = 103.8608,
            pricePerNightUsd = 26,
            maxGuests = 3,
            rating = 4.9,
            description = "Family-run lotus garden homestay.",
            amenities = listOf("Free Wi-Fi", "Breakfast Included"),
            cancellationPolicy = "Free cancellation up to 48h.",
            photoUrls = listOf(R.drawable.stay_room_wood_headboard),
            isAvailable = true,
            hostName = "Sreyneang & Family",
            isFeatured = true,
            isNew = true,
            discountPercent = 15,
        ),
        Listing(
            id = "p3",
            title = "Kep Sea Breeze Homestay",
            type = com.example.stayease.model.StayType.HOMESTAY,
            city = "Kep",
            address = "Crab Market Road, Kep",
            latitude = 10.4833,
            longitude = 104.3167,
            pricePerNightUsd = 29,
            maxGuests = 5,
            rating = 4.6,
            description = "Coastal homestay near Crab Market.",
            amenities = listOf("Free Wi-Fi", "Free Parking"),
            cancellationPolicy = "Free cancellation up to 24h.",
            photoUrls = listOf(R.drawable.stay_pool_loungers),
            isAvailable = true,
            hostName = "Channary Homestay",
            isNew = true,
            discountPercent = 10,
        ),
    )
    StayEaseTheme {
        SearchHomeContent(
            userName = "Sokha Chan",
            isSignedIn = true,
            activeTripsCount = 2,
            allListings = sampleListings,
            savedListingIds = setOf("p1"),
            cityQuery = "",
            checkInDate = java.time.LocalDate.of(2026, 12, 27),
            checkOutDate = java.time.LocalDate.of(2026, 12, 29),
            guestsCount = 2,
            selectedTypes = emptySet(),
            maxPriceUsd = 300,
            onCityQueryChanged = {},
            onCitySelected = {},
            onToggleStayType = {},
            onMaxPriceChanged = {},
            onResetFilters = {},
            onToggleSavedListing = {},
            onListingClick = {},
            onOpenSearchResults = {},
            onMyTripsClick = {},
            onSignOutClick = {},
        )
    }
}
