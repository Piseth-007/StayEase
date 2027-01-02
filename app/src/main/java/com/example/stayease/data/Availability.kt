package com.example.stayease.data

import com.example.stayease.model.Booking
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.model.SearchFilters
import com.example.stayease.model.datesOverlap
import java.time.LocalDate

// Availability rules shared by the mock and Firebase repositories.

internal fun isRoomAvailable(
    listing: Listing,
    roomId: String,
    checkIn: LocalDate,
    checkOut: LocalDate,
    bookings: List<Booking>,
): Boolean {
    if (!checkOut.isAfter(checkIn) || !listing.isAvailable) return false
    if (listing.availableRooms.none { it.id == roomId }) return false

    return bookings.none { booking ->
        booking.listingId == listing.id &&
            booking.status == BookingStatus.CONFIRMED &&
            (booking.roomId.isBlank() || booking.roomId == roomId) &&
            datesOverlap(checkIn, checkOut, booking.checkInDate, booking.checkOutDate)
    }
}

/** Listings matching [filters] with at least one free room that fits the group and budget. */
internal fun searchAvailableListings(
    listings: List<Listing>,
    bookings: List<Booking>,
    filters: SearchFilters,
): List<Listing> {
    val query = filters.cityQuery.trim()
    return listings.filter { listing ->
        val matchesQuery = query.isEmpty() ||
            listOf(listing.city, listing.address, listing.title).any { it.contains(query, ignoreCase = true) }
        val matchesType = filters.selectedTypes.isEmpty() || listing.type in filters.selectedTypes

        matchesQuery && matchesType && listing.rating >= filters.minRating &&
            listing.availableRooms.any { room ->
                room.maxGuests >= filters.guests &&
                    room.pricePerNightUsd <= filters.maxPriceUsd &&
                    isRoomAvailable(listing, room.id, filters.checkInDate, filters.checkOutDate, bookings)
            }
    }.sortedByDescending { it.rating }
}
