package com.rupp.stayease.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rupp.stayease.data.MockStayEaseRepository
import com.rupp.stayease.data.StayEaseRepository
import com.rupp.stayease.model.Booking
import com.rupp.stayease.model.Listing
import com.rupp.stayease.model.SearchFilters
import com.rupp.stayease.model.StayType
import com.rupp.stayease.model.User
import com.rupp.stayease.model.UserRole
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StayEaseViewModel(
    private val repository: StayEaseRepository = MockStayEaseRepository.shared,
) : ViewModel() {

    val currentUser: StateFlow<User?> = repository.currentUser
    val allListings: StateFlow<List<Listing>> = repository.listings
    val allBookings: StateFlow<List<Booking>> = repository.bookings

    private val _filters = MutableStateFlow(SearchFilters())
    val filters: StateFlow<SearchFilters> = _filters.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    val filteredListings: StateFlow<List<Listing>> = combine(
        repository.listings,
        repository.bookings,
        _filters,
    ) { _, _, currentFilters ->
        repository.searchAvailableListings(currentFilters)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = repository.searchAvailableListings(_filters.value),
    )

    val myBookings: StateFlow<List<Booking>> = combine(
        repository.bookings,
        repository.currentUser,
    ) { bookings, user ->
        if (user == null) emptyList()
        else bookings.filter { it.userId == user.id }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun clearAuthError() {
        _authError.value = null
    }

    fun signIn(email: String, password: String, onSuccess: (User) -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            repository.signIn(email, password)
                .onSuccess(onSuccess)
                .onFailure { _authError.value = it.message ?: "Sign in failed" }
        }
    }

    fun registerTraveller(name: String, email: String, password: String, onSuccess: (User) -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            repository.registerTraveller(name, email, password)
                .onSuccess(onSuccess)
                .onFailure { _authError.value = it.message ?: "Registration failed" }
        }
    }

    fun signInDemo(role: UserRole, onSuccess: (User) -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val user = repository.signInDemo(role)
            onSuccess(user)
        }
    }

    fun signOut() {
        repository.signOut()
    }

    fun updateCityQuery(city: String) {
        _filters.update { it.copy(cityQuery = city) }
    }

    fun updateDates(checkIn: LocalDate, checkOut: LocalDate) {
        val safeCheckOut = if (checkOut.isAfter(checkIn)) checkOut else checkIn.plusDays(1)
        _filters.update { it.copy(checkInDate = checkIn, checkOutDate = safeCheckOut) }
    }

    fun updateGuests(guests: Int) {
        _filters.update { it.copy(guests = guests.coerceIn(1, 10)) }
    }

    fun updateMaxPrice(maxPrice: Int) {
        _filters.update { it.copy(maxPriceUsd = maxPrice.coerceIn(15, 300)) }
    }

    fun toggleStayType(type: StayType) {
        _filters.update { state ->
            val updated = if (type in state.selectedTypes) state.selectedTypes - type else state.selectedTypes + type
            state.copy(selectedTypes = updated)
        }
    }

    fun updateMinRating(rating: Double) {
        _filters.update { it.copy(minRating = rating) }
    }

    fun resetFilters() {
        _filters.value = SearchFilters()
    }

    fun getListingById(listingId: String): Listing? = repository.getListingById(listingId)

    fun isListingAvailable(listingId: String, checkIn: LocalDate, checkOut: LocalDate): Boolean {
        return repository.isListingAvailable(listingId, checkIn, checkOut)
    }

    fun createInstantBooking(
        listingId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
        guestsCount: Int,
        onResult: (Result<Booking>) -> Unit,
    ) {
        viewModelScope.launch {
            val result = repository.createInstantBooking(listingId, checkIn, checkOut, guestsCount)
            onResult(result)
        }
    }

    fun cancelBooking(bookingId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.cancelBooking(bookingId)
            onComplete()
        }
    }

    fun saveListing(listing: Listing, onResult: (Result<Listing>) -> Unit) {
        viewModelScope.launch {
            val result = repository.saveListing(listing)
            onResult(result)
        }
    }

    fun toggleListingAvailability(listingId: String, available: Boolean) {
        viewModelScope.launch {
            repository.toggleListingAvailability(listingId, available)
        }
    }
}
