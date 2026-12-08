package com.example.stayease.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Cottage
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.stayease.R
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.model.StayType
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.BookingCardItem
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.OnSlateContainerLight
import com.example.stayease.ui.theme.OnSurfaceVariantLight
import com.example.stayease.ui.theme.OnNavyContainerLight
import com.example.stayease.ui.theme.OnNavyPrimaryLight
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.StayNavy
import com.example.stayease.ui.theme.SurfaceLight
import com.example.stayease.ui.theme.SurfaceVariantLight
import com.example.stayease.ui.theme.NavyContainerLight
import com.example.stayease.ui.theme.NavyPrimaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    modifier: Modifier = Modifier,
    viewModel: StayEaseViewModel = viewModel(),
    onBrowseAsTraveller: () -> Unit = {},
    onSignOut: () -> Unit = {},
    initialTabIndex: Int = 0,
) {
    val listings by viewModel.allListings.collectAsStateWithLifecycle()
    val bookings by viewModel.allBookings.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(initialTabIndex) }
    var editingListing by remember { mutableStateOf<Listing?>(null) }
    var showListingDialog by remember { mutableStateOf(false) }

    val availableCount = listings.count { it.isAvailable }
    val confirmedBookings = bookings.filter { it.status == BookingStatus.CONFIRMED }
    val totalRevenueUsd = confirmedBookings.sumOf { it.totalPriceUsd }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = StayNavy,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White,
                ),
                title = {
                    Column {
                        Text(
                            text = "StayEase Admin",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = "Manage listings & guest arrivals",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                },
                actions = {
                    Surface(
                        onClick = onBrowseAsTraveller,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = "Browse as Traveller",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = onSignOut) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign Out",
                            tint = Color.White,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            if (selectedTabIndex == 0) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingListing = null
                        showListingDialog = true
                    },
                    containerColor = NavyPrimaryLight,
                    contentColor = OnNavyPrimaryLight,
                    shape = RoundedCornerShape(16.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(
                            text = "Add Listing",
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // KPI Summary Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BackgroundLight)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AdminMetricCard(
                    value = "$availableCount/${listings.size}",
                    label = "Listings",
                    modifier = Modifier.weight(1f),
                )
                AdminMetricCard(
                    value = "${confirmedBookings.size}",
                    label = "Confirmed",
                    modifier = Modifier.weight(1f),
                )
                AdminMetricCard(
                    value = "$$totalRevenueUsd",
                    label = "Revenue",
                    modifier = Modifier.weight(1f),
                )
            }

            // Tab Bar
            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = SurfaceLight,
                contentColor = NavyPrimaryLight,
                indicator = {
                    TabRowDefaults.PrimaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTabIndex, matchContentSize = true),
                        color = NavyPrimaryLight,
                    )
                },
                divider = {
                    HorizontalDivider(color = SurfaceVariantLight)
                },
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = {
                        Text(
                            text = "Listings (${listings.size})",
                            fontWeight = if (selectedTabIndex == 0) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    },
                    selectedContentColor = NavyPrimaryLight,
                    unselectedContentColor = NavyPrimaryLight.copy(alpha = 0.85f),
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = {
                        Text(
                            text = "All Bookings (${bookings.size})",
                            fontWeight = if (selectedTabIndex == 1) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    },
                    selectedContentColor = NavyPrimaryLight,
                    unselectedContentColor = NavyPrimaryLight.copy(alpha = 0.85f),
                )
            }

            if (selectedTabIndex == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 14.dp,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(listings, key = { it.id }) { item ->
                        AdminListingCard(
                            listing = item,
                            onToggleAvailability = { available ->
                                viewModel.toggleListingAvailability(item.id, available)
                            },
                            onEditClick = {
                                editingListing = item
                                showListingDialog = true
                            },
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                ) {
                    items(bookings, key = { it.id }) { booking ->
                        BookingCardItem(
                            booking = booking,
                            onCancelClick = {
                                viewModel.cancelBooking(booking.id)
                            },
                        )
                    }
                }
            }
        }
    }

    if (showListingDialog) {
        ListingEditorDialog(
            initial = editingListing,
            onDismiss = { showListingDialog = false },
            onSave = { updated ->
                viewModel.saveListing(updated) { result ->
                    if (result.isSuccess) {
                        showListingDialog = false
                    }
                }
            },
        )
    }
}

@Composable
private fun AdminMetricCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = NavyContainerLight.copy(alpha = 0.55f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = NavyPrimaryLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = OnSurfaceVariantLight,
            )
        }
    }
}

@Composable
private fun AdminListingCard(
    listing: Listing,
    onToggleAvailability: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon: ImageVector = when (listing.type) {
        StayType.HOTEL -> Icons.Default.Hotel
        StayType.GUESTHOUSE -> Icons.Default.Apartment
        StayType.HOMESTAY -> Icons.Default.Cottage
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = SurfaceLight,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(NavyContainerLight)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    NavyPrimaryLight,
                                    NavyPrimaryLight.copy(alpha = 0.78f),
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val primaryPhoto = listing.primaryPhoto
                    if (primaryPhoto != null) {
                        AsyncImage(
                            model = primaryPhoto,
                            contentDescription = listing.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                        if (listing.allPhotos.size > 1) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp),
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Black.copy(alpha = 0.65f),
                            ) {
                                Text(
                                    text = "${listing.allPhotos.size}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = OnNavyPrimaryLight.copy(alpha = 0.9f),
                                modifier = Modifier.size(36.dp),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = listing.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnNavyPrimaryLight.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NavyContainerLight,
                    ) {
                        Text(
                            text = listing.type.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = OnNavyContainerLight,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnSlateContainerLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Text(
                        text = "${listing.city} · $${listing.pricePerNightUsd}/night · ${listing.maxGuests} guests",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariantLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = SurfaceVariantLight)

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = listing.isAvailable,
                        onCheckedChange = onToggleAvailability,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnNavyPrimaryLight,
                            checkedTrackColor = NavyPrimaryLight,
                            uncheckedThumbColor = SurfaceLight,
                            uncheckedTrackColor = SurfaceVariantLight,
                        ),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (listing.isAvailable) "Bookable" else "Paused",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OnSlateContainerLight,
                    )
                }

                OutlinedButton(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, OnSurfaceVariantLight.copy(alpha = 0.3f)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = OnSlateContainerLight,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = OnSurfaceVariantLight,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

private val PresetStayPhotos = listOf(
    R.drawable.stay_rooftop_pool to "Rooftop Pool",
    R.drawable.stay_lobby_reception to "Lobby",
    R.drawable.stay_room_balcony to "Balcony Room",
    R.drawable.stay_room_city_view to "City View",
    R.drawable.stay_room_wood_headboard to "Wood Suite",
    R.drawable.stay_suite_romantic to "Romantic Suite",
    R.drawable.stay_pool_loungers to "Pool Loungers",
    R.drawable.stay_restaurant to "Restaurant",
    R.drawable.stay_room_art to "Art Room",
    R.drawable.stay_national_museum to "Heritage View",
)

@Composable
private fun ListingEditorDialog(
    initial: Listing?,
    onDismiss: () -> Unit,
    onSave: (Listing) -> Unit,
) {
    val context = LocalContext.current
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var city by remember(initial) { mutableStateOf(initial?.city ?: "Phnom Penh") }
    var priceText by remember(initial) { mutableStateOf((initial?.pricePerNightUsd ?: 45).toString()) }
    var guestsText by remember(initial) { mutableStateOf((initial?.maxGuests ?: 2).toString()) }
    var description by remember(initial) {
        mutableStateOf(initial?.description ?: "Comfortable stay with instant booking confirmation.")
    }
    var selectedType by remember(initial) { mutableStateOf(initial?.type ?: StayType.HOTEL) }
    var selectedResIds by remember(initial) { mutableStateOf(initial?.photoUrls.orEmpty()) }
    var selectedUris by remember(initial) { mutableStateOf(initial?.customPhotoUris.orEmpty()) }
    var showPresetPicker by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8),
    ) { uris ->
        if (uris.isNotEmpty()) {
            val newUriStrings = uris.map { uri ->
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                } catch (_: SecurityException) {
                    // Temporary read permission is still valid for this session
                }
                uri.toString()
            }
            selectedUris = (selectedUris + newUriStrings).distinct()
        }
    }

    val allSelectedPhotos: List<Any> = selectedResIds + selectedUris

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Add Listing" else "Edit Listing",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Property Photos Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Property Photos (${allSelectedPhotos.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = OnSlateContainerLight,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = NavyContainerLight,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = "Add from gallery",
                                        tint = NavyPrimaryLight,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "Gallery",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimaryLight,
                                    )
                                }
                            }
                            Surface(
                                onClick = { showPresetPicker = !showPresetPicker },
                                shape = RoundedCornerShape(8.dp),
                                color = if (showPresetPicker) NavyPrimaryLight else SurfaceVariantLight,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Collections,
                                        contentDescription = "Choose preset photos",
                                        tint = if (showPresetPicker) Color.White else NavyPrimaryLight,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "Presets",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (showPresetPicker) Color.White else NavyPrimaryLight,
                                    )
                                }
                            }
                        }
                    }

                    if (allSelectedPhotos.isEmpty()) {
                        Surface(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = BackgroundLight,
                            border = BorderStroke(1.dp, NavyPrimaryLight.copy(alpha = 0.25f)),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = NavyPrimaryLight,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Tap to add photos for carousel",
                                    fontSize = 12.sp,
                                    color = OnSurfaceVariantLight,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            itemsIndexed(allSelectedPhotos) { index, photoModel ->
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            width = if (index == 0) 2.dp else 1.dp,
                                            color = if (index == 0) NavyPrimaryLight else Color(0xFFD5DFEA),
                                            shape = RoundedCornerShape(10.dp),
                                        ),
                                ) {
                                    AsyncImage(
                                        model = photoModel,
                                        contentDescription = "Listing photo ${index + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    if (index == 0) {
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(4.dp),
                                            shape = RoundedCornerShape(4.dp),
                                            color = NavyPrimaryLight.copy(alpha = 0.88f),
                                        ) {
                                            Text(
                                                text = "Cover",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.65f))
                                            .clickable {
                                                when (photoModel) {
                                                    is Int -> selectedResIds = selectedResIds - photoModel
                                                    is String -> selectedUris = selectedUris - photoModel
                                                }
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = showPresetPicker) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Tap presets to add or remove:",
                                fontSize = 11.sp,
                                color = OnSurfaceVariantLight,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PresetStayPhotos) { (resId, label) ->
                                    val isChosen = resId in selectedResIds
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(
                                                width = if (isChosen) 2.dp else 1.dp,
                                                color = if (isChosen) NavyPrimaryLight else Color(0xFFD5DFEA),
                                                shape = RoundedCornerShape(10.dp),
                                            )
                                            .clickable {
                                                selectedResIds = if (isChosen) {
                                                    selectedResIds - resId
                                                } else {
                                                    selectedResIds + resId
                                                }
                                            },
                                    ) {
                                        AsyncImage(
                                            model = resId,
                                            contentDescription = label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        if (isChosen) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(NavyPrimaryLight.copy(alpha = 0.35f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Property Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StayType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.label) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = { Text("USD / Night") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = guestsText,
                        onValueChange = { guestsText = it.filter(Char::isDigit) },
                        label = { Text("Max Guests") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toIntOrNull() ?: 45
                    val maxGuests = (guestsText.toIntOrNull() ?: 2).coerceIn(1, 10)
                    val listing = (initial ?: Listing(
                        id = "",
                        title = title.trim(),
                        type = selectedType,
                        city = city.trim(),
                        address = "${city.trim()}, Cambodia",
                        latitude = 11.5564,
                        longitude = 104.9282,
                        pricePerNightUsd = price,
                        maxGuests = maxGuests,
                        rating = 4.8,
                        description = description.trim(),
                        amenities = listOf("Free Wi-Fi", "Air Conditioning", "Breakfast Included"),
                        cancellationPolicy = "Free cancellation up to 24 hours before check-in.",
                        photoUrls = selectedResIds,
                        customPhotoUris = selectedUris,
                        isAvailable = true,
                        hostName = "StayEase Host",
                    )).copy(
                        title = title.trim(),
                        type = selectedType,
                        city = city.trim(),
                        pricePerNightUsd = price,
                        maxGuests = maxGuests,
                        description = description.trim(),
                        photoUrls = selectedResIds,
                        customPhotoUris = selectedUris,
                    )
                    onSave(listing)
                },
                enabled = title.isNotBlank() && city.isNotBlank(),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "1. Admin - Listings Tab")
@Composable
private fun AdminPanelScreenPreview() {
    StayEaseTheme {
        AdminPanelScreen(initialTabIndex = 0)
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "2. Admin - All Bookings Tab")
@Composable
private fun AdminPanelBookingsPreview() {
    StayEaseTheme {
        AdminPanelScreen(initialTabIndex = 1)
    }
}
