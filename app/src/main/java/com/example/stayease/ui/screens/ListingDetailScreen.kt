
package com.example.stayease.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stayease.data.MockStayEaseRepository
import com.example.stayease.model.Listing
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.StayGreen

private val StayMint = Color(0xFFDDF4EE)
private val StayBackground = Color(0xFFF5F9F7)

@Composable
fun ListingDetailScreen(
    listing: Listing,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onBookNowClick: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        containerColor = StayBackground,
        topBar = {
            Surface(color = StayGreen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                        )
                    }

                    Text(
                        text = listing.city,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                shadowElevation = 12.dp,
                color = Color(0xFFE8F3EF)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$${listing.pricePerNightUsd}",
                                fontSize = 27.sp,
                                fontWeight = FontWeight.Bold,
                                color = StayGreen
                            )
                            Text(
                                text = " / night",
                                fontSize = 15.sp,
                                color = Color.DarkGray
                            )
                        }
                        Text(
                            text = "Instant confirmation · No waiting",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StayGreen
                        )
                    }

                    Button(
                        onClick = onBookNowClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StayGreen
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(58.dp)
                    ) {
                        Text(
                            "Book Now",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Property image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                StayGreen,
                                Color(0xFF269F8C)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (listing.photoUrls.isNotEmpty()) {
                    Image(
                        painter = painterResource(listing.photoUrls.first()),
                        contentDescription = listing.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "⌂",
                            fontSize = 75.sp,
                            color = Color.White
                        )
                        Text(
                            text = listing.title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                        .clip(CircleShape)
                        .background(Color(0x99004D40))
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Text("●", color = Color.White, fontSize = 10.sp)
                    Spacer(Modifier.width(8.dp))
                    Text("●", color = Color.LightGray, fontSize = 10.sp)
                }
            }

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                // Category and rating
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = StayMint,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = listing.type.label,
                            modifier = Modifier.padding(
                                horizontal = 13.dp,
                                vertical = 7.dp
                            ),
                            color = StayGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFE3A020)
                        )
                        Text(
                            text = " ${listing.rating}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                }

                Spacer(Modifier.height(15.dp))

                // Property name
                Text(
                    text = listing.title,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 32.sp
                )

                Spacer(Modifier.height(7.dp))

                Text(
                    text = "Hosted by ${listing.hostName} · Up to ${listing.maxGuests} guests",
                    fontSize = 15.sp,
                    color = Color.DarkGray
                )

                Spacer(Modifier.height(22.dp))

                // Description
                Text(
                    text = listing.description,
                    fontSize = 17.sp,
                    lineHeight = 27.sp,
                    color = Color(0xFF333333)
                )

                Spacer(Modifier.height(26.dp))

                // Amenities
                Text(
                    text = "Amenities",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.horizontalScroll(
                        rememberScrollState()
                    ),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    listing.amenities.forEach { amenity ->
                        AmenityChip(amenity)
                    }
                }

                Spacer(Modifier.height(25.dp))

            }
        }
    }
}

@Composable
private fun AmenityChip(name: String) {
    val amenityIcon = when {
        name.contains("wifi", ignoreCase = true) ->
            Icons.Default.Wifi

        name.contains("pool", ignoreCase = true) ->
            Icons.Default.Pool

        name.contains("breakfast", ignoreCase = true) ->
            Icons.Default.FreeBreakfast

        else -> Icons.Default.CheckCircle
    }

    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(11.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Color.LightGray
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 10.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                amenityIcon,
                contentDescription = null,
                tint = StayGreen,
                modifier = Modifier.size(19.dp)
            )

            Spacer(Modifier.width(7.dp))

            Text(
                text = name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ListingDetailScreenPreview() {
    StayEaseTheme {
        ListingDetailScreen(
            listing = MockStayEaseRepository.sampleListings().first(),
        )
    }
}
