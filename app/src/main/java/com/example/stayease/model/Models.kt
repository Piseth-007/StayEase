package com.rupp.stayease.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class UserRole {
    TRAVELLER,
    ADMIN,
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
)

enum class StayType(val label: String) {
    HOTEL("Hotel"),
    GUESTHOUSE("Guesthouse"),
    HOMESTAY("Homestay"),
}

data class Review(
    val id: String,
    val authorName: String,
    val rating: Double,
    val comment: String,
    val dateLabel: String,
    val verifiedStay: Boolean = true,
)

data class Listing(
    val id: String,
    val title: String,
    val type: StayType,
    val city: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val pricePerNightUsd: Int,
    val maxGuests: Int,
    val rating: Double,
    val description: String,
    val amenities: List<String>,
    val cancellationPolicy: String,
    val photoUrls: List<String>,
    val isAvailable: Boolean = true,
    val hostName: String,
    val reviews: List<Review> = emptyList(),
)

enum class BookingStatus {
    CONFIRMED,
    CANCELLED,
}

data class Booking(
    val id: String,
    val referenceCode: String,
    val listingId: String,
    val listingTitle: String,
    val listingCity: String,
    val listingPhotoUrl: String,
    val listingType: StayType,
    val userId: String,
    val guestName: String,
    val guestEmail: String,
    val checkInDate: LocalDate,
    val checkOutDate: LocalDate,
    val guestsCount: Int,
    val pricePerNightUsd: Int,
    val totalNights: Int,
    val totalPriceUsd: Int,
    val status: BookingStatus,
    val createdAtLabel: String,
)

data class SearchFilters(
    val cityQuery: String = "",
    val checkInDate: LocalDate = LocalDate.now().plusDays(2),
    val checkOutDate: LocalDate = LocalDate.now().plusDays(4),
    val guests: Int = 2,
    val maxPriceUsd: Int = 200,
    val selectedTypes: Set<StayType> = emptySet(),
    val minRating: Double = 0.0,
)

/**
 * Half-open interval overlap check [startA, endA) vs [startB, endB).
 * A guest checking out on May 10 does not conflict with a guest checking in on May 10.
 */
fun datesOverlap(
    startA: LocalDate,
    endA: LocalDate,
    startB: LocalDate,
    endB: LocalDate,
): Boolean {
    return startA.isBefore(endB) && endA.isAfter(startB)
}

fun calculateNights(checkIn: LocalDate, checkOut: LocalDate): Int {
    return ChronoUnit.DAYS.between(checkIn, checkOut).toInt().coerceAtLeast(1)
}
