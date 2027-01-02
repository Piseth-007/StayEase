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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stayease.R
import com.example.stayease.model.Listing
import com.example.stayease.model.StayType
import com.example.stayease.preferences.LocalAppStrings
import com.example.stayease.ui.ExploreSortOption
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.AppDatePickerDialog
import com.example.stayease.ui.components.FilterDialog
import com.example.stayease.ui.components.FilterOptionChip
import com.example.stayease.ui.components.ListingCardItem
import com.example.stayease.ui.theme.AppBackground
import com.example.stayease.ui.theme.AppSurface
import com.example.stayease.ui.theme.AppSurfaceSubtle
import com.example.stayease.ui.theme.BorderLight
import com.example.stayease.ui.theme.DividerLight
import com.example.stayease.ui.theme.ForestGreen
import com.example.stayease.ui.theme.OnSoftSage
import com.example.stayease.ui.theme.SoftSage
import com.example.stayease.ui.theme.SoftSageLight
import com.example.stayease.ui.theme.StayEaseSpacing
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.TextPrimary
import com.example.stayease.ui.theme.TextSecondary
import com.example.stayease.ui.theme.WarmOrange
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ExploreQuickAreas = listOf(
    "All" to "All Areas",
    "Phnom Penh" to "Phnom Penh",
    "Boeung Keng Kang" to "BKK",
    "Daun Penh" to "Daun Penh",
    "Toul Kork" to "Toul Kork",
    "Chamkar Mon" to "Chamkar Mon",
    "Sen Sok" to "Sen Sok",
    "Russey Keo" to "Russey Keo",
    "Siem Reap" to "Siem Reap",
    "Kampot" to "Kampot",
    "Kep" to "Kep",
)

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
    val minPriceUsd by viewModel.minPriceUsd.collectAsStateWithLifecycle()
    val maxPriceUsd by viewModel.maxPriceUsd.collectAsStateWithLifecycle()
    val selectedAmenities by viewModel.selectedAmenities.collectAsStateWithLifecycle()
    val onlyAvailable by viewModel.onlyAvailable.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val savedListingIds by viewModel.savedListingIds.collectAsStateWithLifecycle()

    SearchResultsContent(
        listings = listings,
        cityQuery = cityQuery,
        selectedCity = selectedCity,
        checkInDate = checkInDate,
        checkOutDate = checkOutDate,
        guestsCount = guestsCount,
        selectedTypes = selectedTypes,
        minPriceUsd = minPriceUsd,
        maxPriceUsd = maxPriceUsd,
        selectedAmenities = selectedAmenities,
        onlyAvailable = onlyAvailable,
        sortOption = sortOption,
        savedListingIds = savedListingIds,
        initialSection = initialSection,
        onCityQueryChanged = viewModel::onCityQueryChanged,
        onCitySelected = viewModel::onCitySelected,
        onCheckInDateChanged = viewModel::onCheckInDateChanged,
        onCheckOutDateChanged = viewModel::onCheckOutDateChanged,
        onIncrementGuests = viewModel::incrementGuests,
        onDecrementGuests = viewModel::decrementGuests,
        onToggleStayType = viewModel::toggleStayType,
        onMinPriceChanged = viewModel::onMinPriceChanged,
        onMaxPriceChanged = viewModel::onMaxPriceChanged,
        onToggleAmenity = viewModel::toggleAmenityFilter,
        onOnlyAvailableChanged = viewModel::onOnlyAvailableChanged,
        onSortOptionChanged = viewModel::onSortOptionChanged,
        onResetFilters = viewModel::resetSearchFilters,
        onToggleSavedListing = viewModel::toggleSavedListing,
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
    minPriceUsd: Int,
    maxPriceUsd: Int,
    selectedAmenities: Set<String>,
    onlyAvailable: Boolean,
    sortOption: ExploreSortOption,
    savedListingIds: Set<String>,
    initialSection: String,
    onCityQueryChanged: (String) -> Unit,
    onCitySelected: (String) -> Unit,
    onCheckInDateChanged: (LocalDate) -> Unit,
    onCheckOutDateChanged: (LocalDate) -> Unit,
    onIncrementGuests: () -> Unit,
    onDecrementGuests: () -> Unit,
    onToggleStayType: (StayType) -> Unit,
    onMinPriceChanged: (Int) -> Unit,
    onMaxPriceChanged: (Int) -> Unit,
    onToggleAmenity: (String) -> Unit,
    onOnlyAvailableChanged: (Boolean) -> Unit,
    onSortOptionChanged: (ExploreSortOption) -> Unit,
    onResetFilters: () -> Unit,
    onToggleSavedListing: (String) -> Unit,
    onListingClick: (Listing) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeSection by rememberSaveable(initialSection) { mutableStateOf(initialSection) }
    var showCheckInDatePicker by remember { mutableStateOf(false) }
    var showCheckOutDatePicker by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }

    val shortDateFmt = remember { DateTimeFormatter.ofPattern("dd MMM", Locale.US) }

    val displayedListings = remember(listings, activeSection) {
        when (activeSection) {
            "PROMO" -> listings.filter { it.isPromotion }
            "FEATURED" -> listings.filter { it.isFeatured }
            "NEW" -> listings.filter { it.isNew }
            else -> listings
        }
    }

    val activeFilterCount = selectedTypes.size +
        selectedAmenities.size +
        (if (maxPriceUsd < 300 || minPriceUsd > 0) 1 else 0) +
        (if (!onlyAvailable) 1 else 0)

    val hasAnyFilter = cityQuery.isNotBlank() ||
        selectedCity != "All" ||
        activeSection != "ALL" ||
        activeFilterCount > 0 ||
        sortOption != ExploreSortOption.RECOMMENDED

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AppSurface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                ) {
                    // 1. Search Input + Filter Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = StayEaseSpacing.screenHorizontal,
                                vertical = 12.dp,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(StayEaseSpacing.sm),
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                            color = AppSurfaceSubtle,
                            border = BorderStroke(1.dp, BorderLight),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = "Search",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (cityQuery.isEmpty()) {
                                        val strings = LocalAppStrings.current
                                        Text(
                                            text = if (selectedCity != "All") selectedCity else strings.searchLocationOrProperty,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    BasicTextField(
                                        value = cityQuery,
                                        onValueChange = onCityQueryChanged,
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                        cursorBrush = SolidColor(ForestGreen),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                if (cityQuery.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear search",
                                        tint = TextSecondary,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .clickable { onCityQueryChanged("") },
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { showFilterDialog = true },
                            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                            color = if (activeFilterCount > 0) SoftSage else AppSurface,
                            border = BorderStroke(
                                1.dp,
                                if (activeFilterCount > 0) ForestGreen else BorderLight,
                            ),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = "Filters",
                                    tint = if (activeFilterCount > 0) ForestGreen else TextPrimary,
                                    modifier = Modifier.size(20.dp),
                                )
                                if (activeFilterCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 8.dp, end = 8.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(WarmOrange),
                                    )
                                }
                            }
                        }
                    }

                    // 2. Compact Dates & Guests Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = StayEaseSpacing.screenHorizontal,
                                end = StayEaseSpacing.screenHorizontal,
                                bottom = 12.dp,
                            ),
                        horizontalArrangement = Arrangement.spacedBy(StayEaseSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = AppSurfaceSubtle,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = checkInDate.format(shortDateFmt),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { showCheckInDatePicker = true }
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                )
                                Text("–", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    text = checkOutDate.format(shortDateFmt),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { showCheckOutDatePicker = true }
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AppSurfaceSubtle,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PeopleOutline,
                                    contentDescription = "Guests",
                                    tint = TextSecondary,
                                    modifier = Modifier
                                        .padding(start = 4.dp)
                                        .size(16.dp),
                                )
                                IconButton(
                                    onClick = onDecrementGuests,
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Remove,
                                        contentDescription = "Less guests",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                                Text(
                                    text = "$guestsCount",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                )
                                IconButton(
                                    onClick = onIncrementGuests,
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "More guests",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = DividerLight, thickness = 1.dp)
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Restrained Location & Category + Sort Filters
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Area/District chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = StayEaseSpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(StayEaseSpacing.sm),
                    ) {
                        ExploreQuickAreas.forEach { (key, label) ->
                            val isSelected = selectedCity.equals(key, ignoreCase = true)
                            FilterOptionChip(
                                label = label,
                                selected = isSelected,
                                onClick = { onCitySelected(key) },
                            )
                        }
                    }

                    // Sort + Collection + Availability quick controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = StayEaseSpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(StayEaseSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Sort trigger chip
                        Surface(
                            onClick = { showSortDialog = true },
                            shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
                            color = if (sortOption != ExploreSortOption.RECOMMENDED) SoftSage else AppSurface,
                            border = BorderStroke(
                                1.dp,
                                if (sortOption != ExploreSortOption.RECOMMENDED) ForestGreen else BorderLight,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SwapVert,
                                    contentDescription = null,
                                    tint = if (sortOption != ExploreSortOption.RECOMMENDED) ForestGreen else TextSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = sortOption.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (sortOption != ExploreSortOption.RECOMMENDED) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (sortOption != ExploreSortOption.RECOMMENDED) OnSoftSage else TextPrimary,
                                )
                            }
                        }

                        // Category quick chips
                        StayType.entries.forEach { type ->
                            FilterOptionChip(
                                label = type.label,
                                selected = type in selectedTypes,
                                onClick = { onToggleStayType(type) },
                            )
                        }

                        // Collection quick chips
                        listOf(
                            "FEATURED" to "Featured",
                            "NEW" to "Recently Added",
                            "PROMO" to "Offers",
                        ).forEach { (key, label) ->
                            FilterOptionChip(
                                label = label,
                                selected = activeSection == key,
                                onClick = {
                                    activeSection = if (activeSection == key) "ALL" else key
                                },
                            )
                        }
                    }
                }
            }

            // 2. Results Count Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = StayEaseSpacing.screenHorizontal),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${displayedListings.size} ${if (displayedListings.size == 1) "property" else "properties"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                    )

                    if (hasAnyFilter) {
                        Text(
                            text = "Reset filters",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestGreen,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    activeSection = "ALL"
                                    onResetFilters()
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            // 3. Property Cards or Clean Empty State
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
                            color = SoftSageLight,
                            modifier = Modifier.size(68.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.SearchOff,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                        Text(
                            text = "No matching rooms found",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Try switching districts, widening your price range, or resetting filters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                activeSection = "ALL"
                                onResetFilters()
                            },
                            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreen,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier.height(StayEaseSpacing.buttonHeight),
                        ) {
                            Text("Reset Filters", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            } else {
                items(
                    items = displayedListings,
                    key = { it.id },
                ) { listing ->
                    ListingCardItem(
                        listing = listing,
                        isSaved = listing.id in savedListingIds,
                        onToggleSave = { onToggleSavedListing(listing.id) },
                        onClick = { onListingClick(listing) },
                        modifier = Modifier.padding(horizontal = StayEaseSpacing.screenHorizontal),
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
            minPrice = minPriceUsd,
            onMinPriceChange = onMinPriceChanged,
            maxPrice = maxPriceUsd,
            onPriceChange = onMaxPriceChanged,
            selectedAmenities = selectedAmenities,
            onToggleAmenity = onToggleAmenity,
            onlyAvailable = onlyAvailable,
            onOnlyAvailableChange = onOnlyAvailableChanged,
            onReset = {
                activeSection = "ALL"
                onResetFilters()
            },
            onDismiss = { showFilterDialog = false },
        )
    }

    if (showSortDialog) {
        SortOptionsDialog(
            selected = sortOption,
            onSelect = { option ->
                onSortOptionChanged(option)
                showSortDialog = false
            },
            onDismiss = { showSortDialog = false },
        )
    }
}

@Composable
private fun SortOptionsDialog(
    selected: ExploreSortOption,
    onSelect: (ExploreSortOption) -> Unit,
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
                        text = "Sort by",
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
                ExploreSortOption.entries.forEach { option ->
                    val isSelected = option == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(option) }
                            .background(if (isSelected) SoftSageLight else Color.Transparent)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = option.label,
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

@Preview(showBackground = true, heightDp = 920)
@Composable
private fun SearchResultsScreenPreview() {
    val sampleListings = listOf(
        Listing(
            id = "r1",
            title = "BKK1 Courtyard Guesthouse",
            type = StayType.GUESTHOUSE,
            city = "Phnom Penh",
            address = "Street 306, Boeung Keng Kang 1, Phnom Penh",
            latitude = 11.5515,
            longitude = 104.9255,
            pricePerNightUsd = 32,
            maxGuests = 2,
            rating = 4.7,
            description = "Quiet leafy guesthouse in BKK1.",
            amenities = listOf("Free Wi-Fi", "Work Desk", "Air Conditioning"),
            cancellationPolicy = "Free cancellation up to 12h.",
            photoUrls = listOf(R.drawable.stay_room_city_view),
            isAvailable = true,
            hostName = "Kosal Residence",
            isFeatured = true,
            discountPercent = 15,
        ),
        Listing(
            id = "r2",
            title = "Mekong Breeze Boutique Hotel",
            type = StayType.HOTEL,
            city = "Phnom Penh",
            address = "Sisowath Quay, Daun Penh, Phnom Penh",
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
            isNew = true,
        ),
    )

    StayEaseTheme {
        SearchResultsContent(
            listings = sampleListings,
            cityQuery = "",
            selectedCity = "Phnom Penh",
            checkInDate = LocalDate.now().plusDays(2),
            checkOutDate = LocalDate.now().plusDays(4),
            guestsCount = 2,
            selectedTypes = emptySet(),
            minPriceUsd = 0,
            maxPriceUsd = 300,
            selectedAmenities = emptySet(),
            onlyAvailable = true,
            sortOption = ExploreSortOption.RECOMMENDED,
            savedListingIds = setOf("r1"),
            initialSection = "ALL",
            onCityQueryChanged = {},
            onCitySelected = {},
            onCheckInDateChanged = {},
            onCheckOutDateChanged = {},
            onIncrementGuests = {},
            onDecrementGuests = {},
            onToggleStayType = {},
            onMinPriceChanged = {},
            onMaxPriceChanged = {},
            onToggleAmenity = {},
            onOnlyAvailableChanged = {},
            onSortOptionChanged = {},
            onResetFilters = {},
            onToggleSavedListing = {},
            onListingClick = {},
        )
    }
}
