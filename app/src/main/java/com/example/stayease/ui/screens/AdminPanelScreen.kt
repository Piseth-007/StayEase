package com.example.stayease.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Cottage
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Hotel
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rupp.stayease.ui.theme.BackgroundLight
import com.rupp.stayease.ui.theme.OnSandContainerLight
import com.rupp.stayease.ui.theme.OnSurfaceVariantLight
import com.rupp.stayease.ui.theme.OnTealContainerLight
import com.rupp.stayease.ui.theme.OnTealPrimaryLight
import com.rupp.stayease.ui.theme.StayEaseTheme
import com.rupp.stayease.ui.theme.SurfaceLight
import com.rupp.stayease.ui.theme.SurfaceVariantLight
import com.rupp.stayease.ui.theme.TealContainerLight
import com.rupp.stayease.ui.theme.TealPrimaryLight

private data class StaticListingItem(
    val title: String,
    val typeLabel: String,
    val icon: ImageVector,
    val city: String,
    val pricePerNightUsd: Int,
    val maxGuests: Int,
)

private val staticListings = listOf(
    StaticListingItem(
        title = "Mekong Breeze Boutique Hotel",
        typeLabel = "Hotel",
        icon = Icons.Default.Hotel,
        city = "Phnom Penh",
        pricePerNightUsd = 58,
        maxGuests = 4,
    ),
    StaticListingItem(
        title = "Angkor Lotus Garden Homestay",
        typeLabel = "Homestay",
        icon = Icons.Default.Cottage,
        city = "Siem Reap",
        pricePerNightUsd = 26,
        maxGuests = 3,
    ),
    StaticListingItem(
        title = "Kampot Riverfront Guesthouse",
        typeLabel = "Guesthouse",
        icon = Icons.Default.Apartment,
        city = "Kampot",
        pricePerNightUsd = 34,
        maxGuests = 4,
    ),
    StaticListingItem(
        title = "BKK1 Courtyard Guesthouse",
        typeLabel = "Guesthouse",
        icon = Icons.Default.Apartment,
        city = "Phnom Penh",
        pricePerNightUsd = 32,
        maxGuests = 2,
    ),
    StaticListingItem(
        title = "Royal Heritage Resort & Spa",
        typeLabel = "Hotel",
        icon = Icons.Default.Hotel,
        city = "Siem Reap",
        pricePerNightUsd = 92,
        maxGuests = 4,
    ),
    StaticListingItem(
        title = "Kep Sea Breeze Homestay",
        typeLabel = "Homestay",
        icon = Icons.Default.Cottage,
        city = "Kep",
        pricePerNightUsd = 29,
        maxGuests = 5,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceLight,
                    titleContentColor = OnSandContainerLight,
                ),
                title = {
                    Column {
                        Text(
                            text = "StayEase Admin",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnSandContainerLight,
                        )
                        Text(
                            text = "Manage listings & guest arrivals",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariantLight,
                        )
                    }
                },
                actions = {
                    Surface(
                        onClick = {},
                        shape = CircleShape,
                        color = SurfaceVariantLight,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = "Browse as Traveller",
                                tint = OnSurfaceVariantLight,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign Out",
                            tint = OnSurfaceVariantLight,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {},
                containerColor = TealPrimaryLight,
                contentColor = OnTealPrimaryLight,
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
                    value = "6/6",
                    label = "Listings",
                    modifier = Modifier.weight(1f),
                )
                AdminMetricCard(
                    value = "2",
                    label = "Confirmed",
                    modifier = Modifier.weight(1f),
                )
                AdminMetricCard(
                    value = "$194",
                    label = "Revenue",
                    modifier = Modifier.weight(1f),
                )
            }

            // Static Tab Bar
            PrimaryTabRow(
                selectedTabIndex = 0,
                containerColor = SurfaceLight,
                contentColor = TealPrimaryLight,
                indicator = {
                    TabRowDefaults.PrimaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(0, matchContentSize = true),
                        color = TealPrimaryLight,
                    )
                },
                divider = {
                    HorizontalDivider(color = SurfaceVariantLight)
                },
            ) {
                Tab(
                    selected = true,
                    onClick = {},
                    text = {
                        Text(
                            text = "Listings (6)",
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                    selectedContentColor = TealPrimaryLight,
                    unselectedContentColor = TealPrimaryLight.copy(alpha = 0.85f),
                )
                Tab(
                    selected = false,
                    onClick = {},
                    text = {
                        Text(
                            text = "All Bookings (2)",
                            fontWeight = FontWeight.Medium,
                        )
                    },
                    selectedContentColor = TealPrimaryLight,
                    unselectedContentColor = TealPrimaryLight.copy(alpha = 0.85f),
                )
            }

            // Static Listings Feed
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
                items(staticListings) { item ->
                    AdminListingCard(item = item)
                }
            }
        }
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
        color = TealContainerLight.copy(alpha = 0.55f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = TealPrimaryLight,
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
    item: StaticListingItem,
    modifier: Modifier = Modifier,
) {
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
                // Listing Thumbnail Placeholder
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(TealContainerLight)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    TealPrimaryLight,
                                    TealPrimaryLight.copy(alpha = 0.78f),
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = OnTealPrimaryLight.copy(alpha = 0.9f),
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = OnTealPrimaryLight.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    // Stay Type Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TealContainerLight,
                    ) {
                        Text(
                            text = item.typeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = OnTealContainerLight,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnSandContainerLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Text(
                        text = "${item.city} · $${item.pricePerNightUsd}/night · ${item.maxGuests} guests",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariantLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = SurfaceVariantLight,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Switch(
                        checked = true,
                        onCheckedChange = {},
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnTealPrimaryLight,
                            checkedTrackColor = TealPrimaryLight,
                            uncheckedThumbColor = SurfaceLight,
                            uncheckedTrackColor = SurfaceVariantLight,
                        ),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Bookable",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OnSandContainerLight,
                    )
                }

                OutlinedButton(
                    onClick = {},
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, OnSurfaceVariantLight.copy(alpha = 0.3f)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = OnSandContainerLight,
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AdminPanelScreenPreview() {
    StayEaseTheme {
        AdminPanelScreen()
    }
}
