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
import kotlinx.coroutines.launch

class StayEaseViewModel(
    val repository: StayEaseRepository = MockStayEaseRepository.shared
) : ViewModel() {

    val currentUser: StateFlow<User?> = repository.currentUser
    val bookings: StateFlow<List<Booking>> = repository.bookings

    private val _cityQuery = MutableStateFlow("")
    val cityQuery: StateFlow<String> = _cityQuery.asStateFlow()

    private val _selectedCity = MutableStateFlow("All")
    val selectedCity: StateFlow<String> = _selectedCity.asStateFlow()

    private val _checkInDate = MutableStateFlow(LocalDate.now().plusDays(2))
    val checkInDate: StateFlow<LocalDate> = _checkInDate.asStateFlow()

    private val _checkOutDate = MutableStateFlow(LocalDate.now().plusDays(4))
    val checkOutDate: StateFlow<LocalDate> = _checkOutDate.asStateFlow()

    private val _guestsCount = MutableStateFlow(2)
    val guestsCount: StateFlow<Int> = _guestsCount.asStateFlow()

    private val _selectedTypes = MutableStateFlow<Set<StayType>>(emptySet())
    val selectedTypes: StateFlow<Set<StayType>> = _selectedTypes.asStateFlow()

    private val _maxPriceUsd = MutableStateFlow(300)
    val maxPriceUsd: StateFlow<Int> = _maxPriceUsd.asStateFlow()

    private val _selectedListing = MutableStateFlow<Listing?>(null)
    val selectedListing: StateFlow<Listing?> = _selectedListing.asStateFlow()

    private val _lastCreatedBooking = MutableStateFlow<Booking?>(null)
    val lastCreatedBooking: StateFlow<Booking?> = _lastCreatedBooking.asStateFlow()

    private val _bookingError = MutableStateFlow<String?>(null)
    val bookingError: StateFlow<String?> = _bookingError.asStateFlow()

    init {
        // Automatically sign in as demo traveller if no user signed in
        if (currentUser.value == null) {
            viewModelScope.launch {
                repository.signInDemo(UserRole.TRAVELLER)
            }
        }
    }

    private val searchFiltersFlow = combine(
        _cityQuery,
        _selectedCity,
        _checkInDate,
        _checkOutDate,
        _guestsCount,
    ) { query, cityChip, inDate, outDate, guests ->
        SearchFilters(
            cityQuery = if (cityChip != "All") cityChip else query,
            checkInDate = inDate,
            checkOutDate = outDate,
            guests = guests,
        )
    }

    val filteredListings: StateFlow<List<Listing>> = combine(
        repository.listings,
        searchFiltersFlow,
        _selectedTypes,
        _maxPriceUsd,
    ) { _, filters, types, maxPrice ->
        val finalFilters = filters.copy(
            maxPriceUsd = maxPrice,
            selectedTypes = types,
        )
        repository.searchAvailableListings(finalFilters)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onCityQueryChanged(query: String) {
        _cityQuery.value = query
        if (query.isNotEmpty() && _selectedCity.value != "All") {
            _selectedCity.value = "All"
        }
    }

    fun onCityChipSelected(city: String) {
        _selectedCity.value = city
        if (city != "All") {
            _cityQuery.value = ""
        }
    }

    fun onCheckInDateChanged(date: LocalDate) {
        _checkInDate.value = date
        if (!_checkOutDate.value.isAfter(date)) {
            _checkOutDate.value = date.plusDays(1)
        }
    }

    fun onCheckOutDateChanged(date: LocalDate) {
        if (date.isAfter(_checkInDate.value)) {
            _checkOutDate.value = date
        }
    }

    fun incrementGuests() {
        if (_guestsCount.value < 10) {
            _guestsCount.value += 1
        }
    }

    fun decrementGuests() {
        if (_guestsCount.value > 1) {
            _guestsCount.value -= 1
        }
    }

    fun toggleStayType(type: StayType) {
        val current = _selectedTypes.value
        _selectedTypes.value = if (type in current) {
            current - type
        } else {
            current + type
        }
    }

    fun onMaxPriceChanged(price: Int) {
        _maxPriceUsd.value = price
    }

    fun selectListing(listing: Listing) {
        _selectedListing.value = listing
    }

    fun selectListingById(id: String) {
        _selectedListing.value = repository.getListingById(id)
    }

    fun clearBookingError() {
        _bookingError.value = null
    }

    suspend fun createBooking(
        listingId: String,
        checkIn: LocalDate = _checkInDate.value,
        checkOut: LocalDate = _checkOutDate.value,
        guests: Int = _guestsCount.value,
    ): Result<Booking> {
        val result = repository.createInstantBooking(
            listingId = listingId,
            checkIn = checkIn,
            checkOut = checkOut,
            guestsCount = guests,
        )
        result.onSuccess { booking ->
            _lastCreatedBooking.value = booking
            _bookingError.value = null
        }.onFailure { ex ->
            _bookingError.value = ex.message
        }
        return result
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            repository.cancelBooking(bookingId)
        }
    }

    fun signInDemo(role: UserRole) {
        viewModelScope.launch {
            repository.signInDemo(role)
        }
    }

    fun signOut() {
        repository.signOut()
    }
}
