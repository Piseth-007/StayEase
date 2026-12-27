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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.stayease.R
import com.example.stayease.model.Listing
import com.example.stayease.model.RoomOption
import com.example.stayease.model.StayType
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.AppDatePickerDialog
import com.example.stayease.ui.components.FilterDialog
import com.example.stayease.ui.theme.BackgroundLight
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SearchResultsScreen(
    viewModel: StayEaseViewModel,
    onBackClick: () -> Unit,
    onListingClick: (Listing) -> Unit,
    modifier: Modifier = Modifier,
    initialSection: String = "ALL",
) {
    val listings by viewModel.filteredListings.collectAsStateWithLifecycle()
    val cityQuery by viewModel.cityQuery.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val checkInDate by viewModel.checkInDate.collectAsStateWithLifecycle()
    val checkOutDate by viewModel.checkOutDate.collectAsStateWithLifecycle()
    val guestsCount by viewModel.guestsCount.collectAsStateWithLifecycle()
    val selectedTypes by viewModel.selectedTypes.collectAsStateWithLifecycle()
    val maxPriceUsd by viewModel.maxPriceUsd.collectAsStateWithLifecycle()
    val savedListingIds by viewModel.savedListingIds.collectAsStateWithLifecycle()

    SearchResultsContent(
        listings = listings,
        cityQuery = cityQuery,
        selectedCity = selectedCity,
        checkInDate = checkInDate,
        checkOutDate = checkOutDate,
        guestsCount = guestsCount,
        selectedTypes = selectedTypes,
        maxPriceUsd = maxPriceUsd,
        savedListingIds = savedListingIds,
        initialSection = initialSection,
        onCityQueryChanged = viewModel::onCityQueryChanged,
        onCitySelected = viewModel::onCityChipSelected,
        onCheckInDateChanged = viewModel::onCheckInDateChanged,
        onCheckOutDateChanged = viewModel::onCheckOutDateChanged,
        onIncrementGuests = viewModel::incrementGuests,
        onDecrementGuests = viewModel::decrementGuests,
        onToggleStayType = viewModel::toggleStayType,
        onMaxPriceChanged = viewModel::onMaxPriceChanged,
        onResetFilters = viewModel::resetSearchFilters,
        onToggleSavedListing = viewModel::toggleSavedListing,
        onBackClick = onBackClick,
        onListingClick = onListingClick,
        modifier = modifier,
    )
}

@Composable
private fun SearchResultsContent(
    listings: List<Listing>,
    cityQuery: String,
    selectedCity: String,
    checkInDate: LocalDate,
    checkOutDate: LocalDate,
    guestsCount: Int,
    selectedTypes: Set<StayType>,
    maxPriceUsd: Int,
    savedListingIds: Set<String>,
    initialSection: String,
    onCityQueryChanged: (String) -> Unit,
    onCitySelected: (String) -> Unit,
    onCheckInDateChanged: (LocalDate) -> Unit,
    onCheckOutDateChanged: (LocalDate) -> Unit,
    onIncrementGuests: () -> Unit,
    onDecrementGuests: () -> Unit,
    onToggleStayType: (StayType) -> Unit,
    onMaxPriceChanged: (Int) -> Unit,
    onResetFilters: () -> Unit,
    onToggleSavedListing: (String) -> Unit,
    onBackClick: () -> Unit,
    onListingClick: (Listing) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeSection by rememberSaveable(initialSection) { mutableStateOf(initialSection) }
    var sortByPriceAsc by rememberSaveable { mutableStateOf(false) }
    var showCheckInDatePicker by remember { mutableStateOf(false) }
    var showCheckOutDatePicker by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }

    val dateFmt = remember { DateTimeFormatter.ofPattern("dd MMM", Locale.US) }
    val cities = listOf("All", "Phnom Penh", "Siem Reap", "Kampot", "Kep")

    val displayedListings = remember(listings, activeSection, sortByPriceAsc) {
        val sectionFiltered = when (activeSection) {
            "PROMO" -> listings.filter { it.isPromotion }
            "FEATURED" -> listings.filter { it.isFeatured || it.rating >= 4.8 }
            "NEW" -> listings.filter { it.isNew }
            else -> listings
        }
        if (sortByPriceAsc) {
            sectionFiltered.sortedBy { it.pricePerNightUsd }
        } else {
            sectionFiltered
        }
    }

    val filterBadgeCount = selectedTypes.size + (if (maxPriceUsd < 300) 1 else 0)
    val hasAnyFilter = filterBadgeCount > 0 ||
        selectedCity != "All" ||
        cityQuery.isNotBlank() ||
        activeSection != "ALL" ||
        sortByPriceAsc

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
            // Compact, Integrated Search Top Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = StayNavy,
                shadowElevation = 3.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        onClick = onBackClick,
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    // Clean Inline Pill Search Field
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = StayNavy,
                                modifier = Modifier.size(18.dp),
                            )
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (cityQuery.isEmpty()) {
                                    Text(
                                        text = if (selectedCity != "All") {
                                            "Stays in $selectedCity..."
                                        } else {
                                            "Search city or resort..."
                                        },
                                        fontSize = 14.sp,
                                        color = InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                BasicTextField(
                                    value = cityQuery,
                                    onValueChange = onCityQueryChanged,
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = InkPrimary,
                                    ),
                                    cursorBrush = SolidColor(StayCoral),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (cityQuery.isNotEmpty()) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = InkSecondary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .clickable { onCityQueryChanged("") },
                                )
                            }
                        }
                    }

                    // Warm Coral Filter Button with Badge
                    BadgedBox(
                        badge = {
                            if (filterBadgeCount > 0) {
                                Badge(
                                    containerColor = Color.White,
                                    contentColor = StayCoralDeep,
                                ) {
                                    Text(
                                        text = filterBadgeCount.toString(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        },
                    ) {
                        Surface(
                            onClick = { showFilterDialog = true },
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            color = StayCoral,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Filters",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Slim Single-Bar Dates & Guests Strip
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, OutlineIvory),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Compact Dates Tap Area
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = StayCoral,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = checkInDate.format(dateFmt),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { showCheckInDatePicker = true }
                                    .padding(horizontal = 4.dp, vertical = 3.dp),
                            )
                            Text(
                                text = "–",
                                fontSize = 13.sp,
                                color = InkSecondary,
                            )
                            Text(
                                text = checkOutDate.format(dateFmt),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { showCheckOutDatePicker = true }
                                    .padding(horizontal = 4.dp, vertical = 3.dp),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(20.dp)
                                .background(OutlineIvory)
                        )

                        // Compact Inline Guests Stepper
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.People,
                                contentDescription = null,
                                tint = StayNavy,
                                modifier = Modifier.size(16.dp),
                            )
                            Surface(
                                onClick = onDecrementGuests,
                                shape = CircleShape,
                                color = BackgroundLight,
                                modifier = Modifier.size(24.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Less guests",
                                        tint = InkPrimary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                            Text(
                                text = "$guestsCount",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                            )
                            Surface(
                                onClick = onIncrementGuests,
                                shape = CircleShape,
                                color = BackgroundLight,
                                modifier = Modifier.size(24.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "More guests",
                                        tint = InkPrimary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Single Clean Horizontal Filter Rail (Cities + Curated Sections)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        cities.forEach { city ->
                            val isSelected = selectedCity.equals(city, ignoreCase = true)
                            Surface(
                                onClick = { onCitySelected(city) },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) StayNavy else Color.White,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) StayNavy else OutlineIvory,
                                ),
                            ) {
                                Text(
                                    text = if (city == "All") "All Cities" else city,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else InkPrimary,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }

                    // Subtle Section & Sort Pill Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        listOf(
                            "ALL" to "All Stays",
                            "PROMO" to "Promotions",
                            "FEATURED" to "Featured",
                            "NEW" to "New",
                        ).forEach { (key, label) ->
                            val selected = activeSection == key
                            Surface(
                                onClick = { activeSection = key },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) CoralContainerLight else Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) StayCoral else OutlineIvory,
                                ),
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) OnCoralContainerLight else InkSecondary,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                )
                            }
                        }

                        Surface(
                            onClick = { sortByPriceAsc = !sortByPriceAsc },
                            shape = RoundedCornerShape(10.dp),
                            color = if (sortByPriceAsc) NavyContainerLight else Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                if (sortByPriceAsc) NavyPrimaryLight else OutlineIvory,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapVert,
                                    contentDescription = null,
                                    tint = if (sortByPriceAsc) StayNavy else InkSecondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (sortByPriceAsc) "Price ↑" else "Top Rated",
                                    fontSize = 12.sp,
                                    fontWeight = if (sortByPriceAsc) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sortByPriceAsc) OnNavyContainerLight else InkSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // 3. Clean Results Count Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${displayedListings.size} ${if (displayedListings.size == 1) "property" else "properties"} available",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                    )

                    if (hasAnyFilter) {
                        Text(
                            text = "Clear all",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = StayCoralDeep,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    activeSection = "ALL"
                                    sortByPriceAsc = false
                                    onResetFilters()
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            // 4. Clean Editorial Property Cards or Empty State
            if (displayedListings.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = NavyContainerLight,
                            modifier = Modifier.size(72.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SearchOff,
                                    contentDescription = null,
                                    tint = StayNavy,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                        Text(
                            text = "No matching stays found",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                        Text(
                            text = "Try switching cities, adjusting guest count, or resetting your filters.",
                            fontSize = 13.sp,
                            color = InkSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                activeSection = "ALL"
                                sortByPriceAsc = false
                                onResetFilters()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StayCoral),
                        ) {
                            Text(
                                text = "Reset Filters",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                }
            } else {
                items(
                    items = displayedListings,
                    key = { it.id },
                ) { listing ->
                    CleanResultPropertyCard(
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

    if (showCheckInDatePicker) {
        AppDatePickerDialog(
            initialDate = checkInDate,
            onDateSelected = onCheckInDateChanged,
            onDismiss = { showCheckInDatePicker = false },
        )
    }

    if (showCheckOutDatePicker) {
        AppDatePickerDialog(
            initialDate = checkOutDate,
            minDate = checkInDate.plusDays(1),
            onDateSelected = onCheckOutDateChanged,
            onDismiss = { showCheckOutDatePicker = false },
        )
    }

    if (showFilterDialog) {
        FilterDialog(
            selectedTypes = selectedTypes,
            onToggleType = onToggleStayType,
            maxPrice = maxPriceUsd,
            onPriceChange = onMaxPriceChanged,
            onDismiss = { showFilterDialog = false },
        )
    }
}

@Composable
private fun CleanResultPropertyCard(
    listing: Listing,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val openRoomsCount = listing.availableRooms.size
    val startingPrice = listing.availableRooms.minOfOrNull { it.pricePerNightUsd }
        ?: listing.pricePerNightUsd

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, OutlineIvory),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Photo Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(188.dp),
            ) {
                AsyncImage(
                    model = listing.primaryPhoto ?: R.drawable.stay_lobby_reception,
                    contentDescription = listing.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.06f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.42f),
                                )
                            )
                        )
                )

                // Top-Left Category & Promo Badges
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.94f),
                    ) {
                        Text(
                            text = listing.type.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = StayNavy,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    if (listing.isPromotion) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = StayCoral,
                        ) {
                            Text(
                                text = "-${listing.discountPercent}% OFF",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                // Top-Right Save Heart
                Surface(
                    onClick = onToggleSave,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(34.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isSaved) "Remove from saved" else "Save stay",
                            tint = if (isSaved) StayCoral else InkPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                // Bottom-Left Rooms Count Badge over Photo Scrim
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = StayNavy.copy(alpha = 0.84f),
                ) {
                    Text(
                        text = "$openRoomsCount ${if (openRoomsCount == 1) "room" else "rooms"} available",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            // Clean Info Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = listing.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BackgroundLight,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f", listing.rating),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = InkSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "${listing.city} · ${listing.hostName}",
                        fontSize = 12.sp,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = "From",
                            fontSize = 11.sp,
                            color = InkSecondary,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                        if (listing.isPromotion) {
                            Text(
                                text = "$${listing.originalPriceUsd}",
                                fontSize = 13.sp,
                                color = InkSecondary,
                                textDecoration = TextDecoration.LineThrough,
                                modifier = Modifier.padding(bottom = 2.dp),
                            )
                        }
                        Text(
                            text = "$$startingPrice",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StayNavy,
                        )
                        Text(
                            text = "/ night",
                            fontSize = 12.sp,
                            color = InkSecondary,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NavyContainerLight,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "View Rooms",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StayNavy,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = StayNavy,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 920)
@Composable
private fun SearchResultsScreenPreview() {
    val sampleListings = listOf(
        Listing(
            id = "r1",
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
            cancellationPolicy = "Free cancellation up to 24h.",
            photoUrls = listOf(R.drawable.stay_rooftop_pool),
            isAvailable = true,
            hostName = "Dara Hospitality Group",
            isFeatured = true,
            discountPercent = 20,
            rooms = listOf(
                RoomOption("r1-a", "Deluxe River View", "1 King Bed", 2, 32, 58),
                RoomOption("r1-b", "Mekong Suite", "1 King + Sofa", 4, 52, 96),
            ),
        ),
        Listing(
            id = "r2",
            title = "Angkor Lotus Garden Homestay",
            type = StayType.HOMESTAY,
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
            rooms = listOf(
                RoomOption("r2-a", "Garden Room", "1 Queen Bed", 2, 26, 26),
                RoomOption("r2-b", "Family Triple", "1 King + 1 Single", 3, 36, 38),
            ),
        ),
    )
    StayEaseTheme {
        SearchResultsContent(
            listings = sampleListings,
            cityQuery = "",
            selectedCity = "All",
            checkInDate = LocalDate.of(2026, 12, 27),
            checkOutDate = LocalDate.of(2026, 12, 29),
            guestsCount = 2,
            selectedTypes = emptySet(),
            maxPriceUsd = 300,
            savedListingIds = setOf("r1"),
            initialSection = "ALL",
            onCityQueryChanged = {},
            onCitySelected = {},
            onCheckInDateChanged = {},
            onCheckOutDateChanged = {},
            onIncrementGuests = {},
            onDecrementGuests = {},
            onToggleStayType = {},
            onMaxPriceChanged = {},
            onResetFilters = {},
            onToggleSavedListing = {},
            onBackClick = {},
            onListingClick = {},
        )
    }
}
