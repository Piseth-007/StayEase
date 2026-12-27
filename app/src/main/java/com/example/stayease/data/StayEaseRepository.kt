package com.example.stayease.data

import com.example.stayease.model.Booking
import com.example.stayease.model.Listing
import com.example.stayease.model.Review
import com.example.stayease.model.SearchFilters
import com.example.stayease.model.User
import com.example.stayease.model.UserRole
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow

interface StayEaseRepository {
    val currentUser: StateFlow<User?>
    val listings: StateFlow<List<Listing>>
    val bookings: StateFlow<List<Booking>>
    val savedListingIds: StateFlow<Set<String>>

    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun signInWithGoogle(idToken: String): Result<User>
    suspend fun registerTraveller(name: String, email: String, password: String): Result<User>
    suspend fun signInDemo(role: UserRole): User
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    suspend fun updateUserProfile(
        name: String,
        phone: String,
        city: String,
        bio: String,
    ): Result<User>
    fun signOut()

    fun getListingById(id: String): Listing?
    fun isRoomAvailable(
        listingId: String,
        roomId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
    ): Boolean
    fun isListingAvailable(
        listingId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
    ): Boolean

    fun searchAvailableListings(filters: SearchFilters): List<Listing>

    suspend fun toggleSavedListing(listingId: String): Result<Unit>

    suspend fun addReview(
        listingId: String,
        rating: Double,
        comment: String,
    ): Result<Review>

    suspend fun createInstantBooking(
        listingId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
        guestsCount: Int,
        roomId: String = "",
        roomName: String = "",
        roomPriceUsd: Int? = null,
        guestName: String? = null,
        guestEmail: String? = null,
        guestPhone: String = "",
        specialRequests: String = "",
    ): Result<Booking>

    suspend fun cancelBooking(bookingId: String): Result<Unit>

    suspend fun saveListing(listing: Listing): Result<Listing>
    suspend fun deleteListing(listingId: String): Result<Unit>
    suspend fun toggleListingAvailability(listingId: String, available: Boolean)
}
