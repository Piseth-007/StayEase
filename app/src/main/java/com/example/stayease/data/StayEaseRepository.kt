package com.example.stayease.data

import com.example.stayease.model.Booking
import com.example.stayease.model.Listing
import com.example.stayease.model.SearchFilters
import com.example.stayease.model.User
import com.example.stayease.model.UserRole
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow

interface StayEaseRepository {
    val currentUser: StateFlow<User?>
    val listings: StateFlow<List<Listing>>
    val bookings: StateFlow<List<Booking>>

    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun registerTraveller(name: String, email: String, password: String): Result<User>
    suspend fun signInDemo(role: UserRole): User
    suspend fun updateUserProfile(
        name: String,
        phone: String,
        city: String,
        bio: String,
    ): Result<User>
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
