package com.example.stayease.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rupp.stayease.model.StayType
import com.rupp.stayease.model.BookingStatus

@Composable
fun ListingPhoto(
    photoUrl: String,
    title: String,
    stayType: StayType,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier)
}

@Composable
fun StayTypeBadge(type: StayType, modifier: Modifier = Modifier) {
    Text(text = type.label, modifier = modifier)
}

@Composable
fun BookingStatusBadge(status: BookingStatus, modifier: Modifier = Modifier) {
    Text(text = status.name, modifier = modifier)
}
