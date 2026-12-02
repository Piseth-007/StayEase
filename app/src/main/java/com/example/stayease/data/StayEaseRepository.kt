package com.rupp.stayease.data

import com.rupp.stayease.model.Booking
import com.rupp.stayease.model.Listing
import com.rupp.stayease.model.SearchFilters
import com.rupp.stayease.model.User
import com.rupp.stayease.model.UserRole
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow

/**
 * Clean abstraction for StayEase backend operations.
 * Mapped directly to Firebase Auth, Cloud Firestore, and Firebase Storage in production.
 */
interface StayEaseRepository {
    val currentUser: StateFlow<User?>
    val listings: StateFlow<List<Listing>>
    val bookings: StateFlow<List<Booking>>

    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun registerTraveller(name: String, email: String, password: String): Result<User>
    suspend fun signInDemo(role: UserRole): User
    fun signOut()

    fun getListingById(id: String): Listing?
    fun isListingAvailable(
        listingId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
    ): Boolean

    fun searchAvailableListings(filters: SearchFilters): List<Listing>

    suspend fun createInstantBooking(
        listingId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
        guestsCount: Int,
    ): Result<Booking>

    suspend fun cancelBooking(bookingId: String): Result<Unit>

    suspend fun saveListing(listing: Listing): Result<Listing>
    suspend fun toggleListingAvailability(listingId: String, available: Boolean)
}
