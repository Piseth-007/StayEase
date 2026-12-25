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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Cottage
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.stayease.R
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.model.StayType
import com.example.stayease.ui.StayEaseViewModel
import com.example.stayease.ui.components.BookingCardItem
import com.example.stayease.ui.components.StayEaseLogoMark
import com.example.stayease.ui.components.StayEaseWordmark
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.CancelledRed
import com.example.stayease.ui.theme.CancelledRedBg
import com.example.stayease.ui.theme.CoralContainerLight
import com.example.stayease.ui.theme.InkPrimary
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.NavyContainerLight
import com.example.stayease.ui.theme.NavyPrimaryLight
import com.example.stayease.ui.theme.OnCoralContainerLight
import com.example.stayease.ui.theme.OnNavyContainerLight
import com.example.stayease.ui.theme.OnNavyPrimaryLight
import com.example.stayease.ui.theme.OnSlateContainerLight
import com.example.stayease.ui.theme.OnSurfaceVariantLight
import com.example.stayease.ui.theme.OutlineIvory
import com.example.stayease.ui.theme.StayCoral
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.StayNavy
import com.example.stayease.ui.theme.SurfaceLight
import com.example.stayease.ui.theme.SurfaceVariantLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    modifier: Modifier = Modifier,
    viewModel: StayEaseViewModel = viewModel(),
    onBrowseAsTraveller: () -> Unit = {},
    onPreviewListing: (Listing) -> Unit = {},
    onSignOut: () -> Unit = {},
    initialTabIndex: Int = 0,
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StayEaseLogoMark(size = 34.dp)
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                StayEaseWordmark(fontSize = 19.sp, onDarkSurface = true)
                                Text(
                                    text = "Admin",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.88f),
                                )
                            }
                            Text(
                                text = "Manage listings & guest arrivals",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                        }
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
                    containerColor = StayCoral,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(
                            text = "Create Room",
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
                            onPreviewClick = {
                                onPreviewListing(item)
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
            defaultHostName = currentUser?.name?.takeIf { it.isNotBlank() } ?: "StayEase Host",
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
    onPreviewClick: () -> Unit,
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

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onPreviewClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, OutlineIvory),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = NavyPrimaryLight,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Preview room detail",
                            modifier = Modifier.size(16.dp),
                            tint = NavyPrimaryLight,
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Preview",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    OutlinedButton(
                        onClick = onEditClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, OutlineIvory),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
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
                        Spacer(modifier = Modifier.width(5.dp))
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

private val PresetCityCoordinates = listOf(
    Triple("Phnom Penh", 11.5564, 104.9282),
    Triple("Siem Reap", 13.3633, 103.8564),
    Triple("Kampot", 10.6104, 104.1817),
    Triple("Kep", 10.4833, 104.3167),
)

private val PresetAmenities = listOf(
    "Free Wi-Fi",
    "Air Conditioning",
    "Breakfast Included",
    "Rooftop Pool",
    "Free Parking",
    "Airport Pickup",
    "Work Desk",
    "Private Balcony",
    "Spa & Massage",
    "24h Check-in",
)

private val PresetCancellationPolicies = listOf(
    "24h Free Cancel" to "Free cancellation up to 24 hours before check-in. Full refund guaranteed.",
    "48h Free Cancel" to "Free cancellation up to 48 hours before check-in.",
    "Flexible 12h" to "Flexible: cancel anytime up to 12 hours before arrival.",
    "Non-refundable" to "Non-refundable booking. Date changes subject to room availability.",
)

@Composable
private fun ListingEditorDialog(
    initial: Listing?,
    defaultHostName: String = "StayEase Host",
    onDismiss: () -> Unit,
    onSave: (Listing) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        ListingEditorContent(
            initial = initial,
            defaultHostName = defaultHostName,
            onDismiss = onDismiss,
            onSave = onSave,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListingEditorContent(
    initial: Listing?,
    defaultHostName: String = "StayEase Host",
    onDismiss: () -> Unit,
    onSave: (Listing) -> Unit,
) {
    val context = LocalContext.current

    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var hostName by remember(initial) { mutableStateOf(initial?.hostName ?: defaultHostName) }
    var selectedType by remember(initial) { mutableStateOf(initial?.type ?: StayType.HOTEL) }
    var priceText by remember(initial) { mutableStateOf((initial?.pricePerNightUsd ?: 45).toString()) }
    var guestsText by remember(initial) { mutableStateOf((initial?.maxGuests ?: 2).toString()) }
    var isAvailable by remember(initial) { mutableStateOf(initial?.isAvailable ?: true) }
    var description by remember(initial) {
        mutableStateOf(
            initial?.description
                ?: "Sunlit boutique room with instant booking confirmation and attentive local hospitality."
        )
    }

    var city by remember(initial) { mutableStateOf(initial?.city ?: "Phnom Penh") }
    var address by remember(initial) { mutableStateOf(initial?.address.orEmpty()) }
    var latitudeText by remember(initial) { mutableStateOf((initial?.latitude ?: 11.5564).toString()) }
    var longitudeText by remember(initial) { mutableStateOf((initial?.longitude ?: 104.9282).toString()) }

    var selectedAmenities by remember(initial) {
        mutableStateOf(
            initial?.amenities?.takeIf { it.isNotEmpty() }
                ?: listOf("Free Wi-Fi", "Air Conditioning", "Breakfast Included")
        )
    }
    var customAmenityInput by remember { mutableStateOf("") }

    var cancellationPolicy by remember(initial) {
        mutableStateOf(
            initial?.cancellationPolicy
                ?: PresetCancellationPolicies.first().second
        )
    }

    var selectedResIds by remember(initial) { mutableStateOf(initial?.photoUrls.orEmpty()) }
    var selectedUris by remember(initial) { mutableStateOf(initial?.customPhotoUris.orEmpty()) }
    var showPresetPicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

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

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NavyPrimaryLight,
        unfocusedBorderColor = OutlineIvory,
        focusedLabelColor = NavyPrimaryLight,
        unfocusedLabelColor = InkSecondary,
        focusedTextColor = InkPrimary,
        unfocusedTextColor = InkPrimary,
        cursorColor = NavyPrimaryLight,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
    )

    fun submitListing() {
        val cleanTitle = title.trim()
        val cleanCity = city.trim()
        val cleanAddress = address.trim().ifBlank { "$cleanCity, Cambodia" }
        val cleanHost = hostName.trim().ifBlank { defaultHostName }
        val cleanDesc = description.trim()
        val cleanPolicy = cancellationPolicy.trim().ifBlank { PresetCancellationPolicies.first().second }
        val parsedPrice = priceText.toIntOrNull()
        val parsedGuests = guestsText.toIntOrNull()
        val parsedLat = latitudeText.trim().toDoubleOrNull()
        val parsedLng = longitudeText.trim().toDoubleOrNull()

        when {
            cleanTitle.isBlank() -> {
                validationError = "Please enter a room or property title."
                return
            }
            cleanCity.isBlank() -> {
                validationError = "Please enter a city."
                return
            }
            parsedPrice == null || parsedPrice <= 0 -> {
                validationError = "Price per night must be greater than $0."
                return
            }
            parsedGuests == null || parsedGuests !in 1..20 -> {
                validationError = "Max guests must be between 1 and 20."
                return
            }
            cleanDesc.isBlank() -> {
                validationError = "Please add a room description so guests know what to expect."
                return
            }
            parsedLat == null || parsedLat !in -90.0..90.0 || parsedLng == null || parsedLng !in -180.0..180.0 -> {
                validationError = "Please enter valid map coordinates (latitude & longitude)."
                return
            }
        }

        val finalAmenities = selectedAmenities
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .ifEmpty { listOf("Free Wi-Fi") }

        val listing = (initial ?: Listing(
            id = "",
            title = cleanTitle,
            type = selectedType,
            city = cleanCity,
            address = cleanAddress,
            latitude = parsedLat,
            longitude = parsedLng,
            pricePerNightUsd = parsedPrice,
            maxGuests = parsedGuests,
            rating = 4.8,
            description = cleanDesc,
            amenities = finalAmenities,
            cancellationPolicy = cleanPolicy,
            photoUrls = selectedResIds,
            customPhotoUris = selectedUris,
            isAvailable = isAvailable,
            hostName = cleanHost,
        )).copy(
            title = cleanTitle,
            type = selectedType,
            city = cleanCity,
            address = cleanAddress,
            latitude = parsedLat,
            longitude = parsedLng,
            pricePerNightUsd = parsedPrice,
            maxGuests = parsedGuests,
            description = cleanDesc,
            amenities = finalAmenities,
            cancellationPolicy = cleanPolicy,
            photoUrls = selectedResIds,
            customPhotoUris = selectedUris,
            isAvailable = isAvailable,
            hostName = cleanHost,
        )
        onSave(listing)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
                Surface(color = StayNavy) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                )
                            }
                            Column {
                                Text(
                                    text = if (initial == null) "Create Room" else "Edit Room",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "All fields sync directly with Room Detail",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.78f),
                                )
                            }
                        }

                        Button(
                            onClick = { submitListing() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StayCoral,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier.padding(end = 8.dp),
                        ) {
                            Text(
                                text = if (initial == null) "Publish" else "Save",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AnimatedVisibility(visible = validationError != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = CancelledRedBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = CancelledRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = validationError.orEmpty(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = CancelledRed,
                            )
                        }
                    }
                }

                // 1. Room Photos (Carousel)
                EditorSectionCard(
                    title = "Room Photos (${allSelectedPhotos.size})",
                    subtitle = "Shown in the top photo carousel on Room Detail",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = NavyContainerLight,
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "Add from gallery",
                                    tint = NavyPrimaryLight,
                                    modifier = Modifier.size(17.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add from Gallery",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimaryLight,
                                )
                            }
                        }

                        Surface(
                            onClick = { showPresetPicker = !showPresetPicker },
                            shape = RoundedCornerShape(10.dp),
                            color = if (showPresetPicker) NavyPrimaryLight else SurfaceVariantLight,
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Collections,
                                    contentDescription = "Choose preset photos",
                                    tint = if (showPresetPicker) Color.White else NavyPrimaryLight,
                                    modifier = Modifier.size(17.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showPresetPicker) "Hide Presets" else "Preset Photos",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showPresetPicker) Color.White else NavyPrimaryLight,
                                )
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
                                .height(76.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = BackgroundLight,
                            border = BorderStroke(1.dp, OutlineIvory),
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
                                    text = "Tap to select photos for the room carousel",
                                    fontSize = 13.sp,
                                    color = InkSecondary,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(allSelectedPhotos) { index, photoModel ->
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (index == 0) 2.dp else 1.dp,
                                            color = if (index == 0) StayCoral else OutlineIvory,
                                            shape = RoundedCornerShape(12.dp),
                                        ),
                                ) {
                                    AsyncImage(
                                        model = photoModel,
                                        contentDescription = "Room photo ${index + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    if (index == 0) {
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(4.dp),
                                            shape = RoundedCornerShape(4.dp),
                                            color = StayNavy.copy(alpha = 0.9f),
                                        ) {
                                            Text(
                                                text = "Cover",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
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
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = showPresetPicker) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Tap preset images to add or remove:",
                                fontSize = 12.sp,
                                color = InkSecondary,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PresetStayPhotos) { (resId, label) ->
                                    val isChosen = resId in selectedResIds
                                    Box(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(
                                                width = if (isChosen) 2.dp else 1.dp,
                                                color = if (isChosen) StayCoral else OutlineIvory,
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
                                                    .background(StayNavy.copy(alpha = 0.45f)),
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

                // 2. Room Basics (Title, Category, Host, Price, Guests, Availability)
                EditorSectionCard(
                    title = "Room Basics",
                    subtitle = "Displayed at the top and booking bar of Room Detail",
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            validationError = null
                        },
                        label = { Text("Room / Property Title") },
                        placeholder = { Text("e.g. Mekong Breeze Deluxe Suite") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        text = "Stay Category",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSecondary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StayType.entries.forEach { type ->
                            val selected = selectedType == type
                            Surface(
                                onClick = { selectedType = type },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) NavyPrimaryLight else BackgroundLight,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) NavyPrimaryLight else OutlineIvory,
                                ),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = type.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.White else InkPrimary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = hostName,
                        onValueChange = { hostName = it },
                        label = { Text("Host / Owner Name") },
                        placeholder = { Text("e.g. Dara Hospitality Group") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = {
                                priceText = it.filter(Char::isDigit)
                                validationError = null
                            },
                            label = { Text("Price (USD / Night)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = guestsText,
                            onValueChange = {
                                guestsText = it.filter(Char::isDigit)
                                validationError = null
                            },
                            label = { Text("Max Guests") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BackgroundLight)
                            .clickable { isAvailable = !isAvailable }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Instant Booking Availability",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary,
                            )
                            Text(
                                text = if (isAvailable) "Visible and bookable by guests" else "Paused from search results",
                                fontSize = 11.sp,
                                color = InkSecondary,
                            )
                        }
                        Switch(
                            checked = isAvailable,
                            onCheckedChange = { isAvailable = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = StayCoral,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = OutlineIvory,
                                uncheckedBorderColor = Color.Transparent,
                            ),
                        )
                    }
                }

                // 3. Description
                EditorSectionCard(
                    title = "Room Description",
                    subtitle = "Highlight the room view, bed setup, and nearby attractions",
                ) {
                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            validationError = null
                        },
                        label = { Text("Description") },
                        placeholder = { Text("Describe what makes this room comfortable and unique...") },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // 4. Amenities (Multi-select + Custom)
                EditorSectionCard(
                    title = "Amenities (${selectedAmenities.size})",
                    subtitle = "Shown as chips in the Amenities section on Room Detail",
                ) {
                    val allChipAmenities = (PresetAmenities + selectedAmenities).distinct()
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        allChipAmenities.forEach { amenity ->
                            val isSelected = amenity in selectedAmenities
                            Surface(
                                onClick = {
                                    selectedAmenities = if (isSelected) {
                                        selectedAmenities - amenity
                                    } else {
                                        selectedAmenities + amenity
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) CoralContainerLight else BackgroundLight,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) StayCoral else OutlineIvory,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = OnCoralContainerLight,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                    Text(
                                        text = amenity,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) OnCoralContainerLight else InkPrimary,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = customAmenityInput,
                            onValueChange = { customAmenityInput = it },
                            label = { Text("Custom Amenity") },
                            placeholder = { Text("e.g. River View, Free Kayaks") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                val cleaned = customAmenityInput.trim()
                                if (cleaned.isNotBlank() && cleaned !in selectedAmenities) {
                                    selectedAmenities = selectedAmenities + cleaned
                                }
                                customAmenityInput = ""
                            },
                            enabled = customAmenityInput.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyPrimaryLight,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add amenity",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                // 5. Location & Map Coordinates
                EditorSectionCard(
                    title = "Location & Map Pin",
                    subtitle = "Used for the Location card and Google Maps directions",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PresetCityCoordinates.forEach { (presetCity, presetLat, presetLng) ->
                            val isSelected = city.equals(presetCity, ignoreCase = true)
                            Surface(
                                onClick = {
                                    city = presetCity
                                    latitudeText = presetLat.toString()
                                    longitudeText = presetLng.toString()
                                    validationError = null
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) NavyContainerLight else BackgroundLight,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) NavyPrimaryLight else OutlineIvory,
                                ),
                            ) {
                                Text(
                                    text = presetCity,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) OnNavyContainerLight else InkPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = city,
                        onValueChange = {
                            city = it
                            validationError = null
                        },
                        label = { Text("City") },
                        placeholder = { Text("e.g. Siem Reap") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Street Address") },
                        placeholder = { Text("e.g. Sisowath Quay, Daun Penh, Phnom Penh") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = StayCoral,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = latitudeText,
                            onValueChange = {
                                latitudeText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == '-' }
                                validationError = null
                            },
                            label = { Text("Latitude") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = longitudeText,
                            onValueChange = {
                                longitudeText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == '-' }
                                validationError = null
                            },
                            label = { Text("Longitude") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // 6. Cancellation Policy
                EditorSectionCard(
                    title = "Cancellation Policy",
                    subtitle = "Shown on Room Detail and Booking Confirmation",
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PresetCancellationPolicies.forEach { (label, fullText) ->
                            val isSelected = cancellationPolicy.trim() == fullText
                            Surface(
                                onClick = { cancellationPolicy = fullText },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) NavyContainerLight else BackgroundLight,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) NavyPrimaryLight else OutlineIvory,
                                ),
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) OnNavyContainerLight else InkPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = cancellationPolicy,
                        onValueChange = { cancellationPolicy = it },
                        label = { Text("Policy Details") },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
}

@Composable
private fun EditorSectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineIvory),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = InkSecondary,
                )
            }
            content()
        }
    }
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

@Preview(showBackground = true, showSystemUi = true, name = "3. Create Room Form")
@Composable
private fun ListingEditorDialogPreview() {
    StayEaseTheme {
        ListingEditorContent(
            initial = null,
            defaultHostName = "Sal (StayEase Admin)",
            onDismiss = {},
            onSave = {},
        )
    }
}
