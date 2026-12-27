package com.example.stayease.model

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
    val phone: String = "",
    val city: String = "Phnom Penh, Cambodia",
    val memberSince: String = "2026",
    val bio: String = "",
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

data class RoomOption(
    val id: String,
    val name: String,
    val bedConfig: String,
    val maxGuests: Int,
    val sizeSqm: Int = 28,
    val pricePerNightUsd: Int,
    val amenities: List<String> = emptyList(),
    val photoResId: Int = 0,
    val photoUri: String? = null,
    val isAvailable: Boolean = true,
) {
    val primaryPhoto: Any?
        get() = photoUri?.takeIf { it.isNotBlank() } ?: photoResId.takeIf { it != 0 }
}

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
    val photoUrls: List<Int>,
    val customPhotoUris: List<String> = emptyList(),
    val isAvailable: Boolean = true,
    val hostName: String,
    val reviews: List<Review> = emptyList(),
    val isFeatured: Boolean = false,
    val isNew: Boolean = false,
    val discountPercent: Int = 0,
    val rooms: List<RoomOption> = emptyList(),
) {
    val allPhotos: List<Any>
        get() = photoUrls + customPhotoUris

    val primaryPhoto: Any?
        get() = allPhotos.firstOrNull()

    val isPromotion: Boolean
        get() = discountPercent > 0

    val originalPriceUsd: Int
        get() = if (discountPercent in 1..90) {
            ((pricePerNightUsd * 100.0) / (100 - discountPercent)).toInt()
        } else {
            pricePerNightUsd
        }

    /**
     * All room types belonging to this property. Falls back to a default Standard Room
     * when a listing has not defined explicit multiple room options yet.
     */
    val effectiveRooms: List<RoomOption>
        get() = rooms.ifEmpty {
            listOf(
                RoomOption(
                    id = "$id-standard",
                    name = "Standard ${type.label} Room",
                    bedConfig = if (maxGuests >= 3) "1 King + 1 Single Bed" else "1 Queen Bed",
                    maxGuests = maxGuests,
                    sizeSqm = 28,
                    pricePerNightUsd = pricePerNightUsd,
                    amenities = amenities.take(3),
                    photoResId = photoUrls.firstOrNull() ?: 0,
                    photoUri = customPhotoUris.firstOrNull(),
                    isAvailable = isAvailable,
                )
            )
        }

    val availableRooms: List<RoomOption>
        get() = effectiveRooms.filter { it.isAvailable }
}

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
    val listingPhotoUrl: Int,
    val listingPhotoUri: String? = null,
    val listingType: StayType,
    val roomId: String = "",
    val roomName: String = "",
    val userId: String,
    val guestName: String,
    val guestEmail: String,
    val guestPhone: String = "",
    val specialRequests: String = "",
    val checkInDate: LocalDate,
    val checkOutDate: LocalDate,
    val guestsCount: Int,
    val pricePerNightUsd: Int,
    val totalNights: Int,
    val totalPriceUsd: Int,
    val status: BookingStatus,
    val createdAtLabel: String,
) {
    val primaryPhoto: Any?
        get() = listingPhotoUri?.takeIf { it.isNotBlank() } ?: listingPhotoUrl.takeIf { it != 0 }
}

data class SearchFilters(
    val cityQuery: String = "",
    val checkInDate: LocalDate = LocalDate.now().plusDays(2),
    val checkOutDate: LocalDate = LocalDate.now().plusDays(4),
    val guests: Int = 2,
    val maxPriceUsd: Int = 200,
    val selectedTypes: Set<StayType> = emptySet(),
    val minRating: Double = 0.0,
)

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
