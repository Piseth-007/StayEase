package com.example.stayease

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** [continueTo] is the booking step to resume after signing in, if the guest was mid-booking. */
@Serializable
data class SignInKey(
    val continueTo: GuestInfoKey? = null,
) : NavKey

@Serializable
data object SearchHomeKey : NavKey

@Serializable
data class SearchResultsKey(
    val section: String = "ALL",
) : NavKey

@Serializable
data class ListingDetailKey(
    val listingId: String,
) : NavKey

@Serializable
data class GuestInfoKey(
    val listingId: String,
    val roomId: String,
    val checkInIso: String,
    val checkOutIso: String,
    val guests: Int,
    val hostQuestion: String = "",
) : NavKey

@Serializable
data class BookingConfirmKey(
    val listingId: String,
    val roomId: String = "",
    val roomName: String = "",
    val roomPriceUsd: Int = 0,
    val guestName: String = "",
    val guestEmail: String = "",
    val guestPhone: String = "",
    val specialRequests: String = "",
    val checkInIso: String,
    val checkOutIso: String,
    val guests: Int,
) : NavKey

@Serializable
data object MyTripsKey : NavKey

@Serializable
data object SavedStaysKey : NavKey

@Serializable
data object ProfileKey : NavKey

@Serializable
data object AdminPanelKey : NavKey
