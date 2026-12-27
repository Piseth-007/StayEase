package com.example.stayease.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stayease.data.StayEaseRepository
import com.example.stayease.data.StayEaseRepositoryProvider
import com.example.stayease.data.firebase.FirebaseStayEaseRepository
import com.example.stayease.model.Booking
import com.example.stayease.model.Listing
import com.example.stayease.model.Review
import com.example.stayease.model.SearchFilters
import com.example.stayease.model.StayType
import com.example.stayease.model.User
import com.example.stayease.model.UserRole
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StayEaseViewModel(
    val repository: StayEaseRepository = StayEaseRepositoryProvider.repository
) : ViewModel() {

    val currentUser: StateFlow<User?> = repository.currentUser
    val allListings: StateFlow<List<Listing>> = repository.listings
    val allBookings: StateFlow<List<Booking>> = repository.bookings
    val savedListingIds: StateFlow<Set<String>> = repository.savedListingIds

    val bookings: StateFlow<List<Booking>> = combine(
        repository.bookings,
        repository.currentUser,
    ) { all, user ->
        when {
            user == null -> all.filter { it.userId.startsWith("guest-") }
            user.role == UserRole.ADMIN -> all
            else -> all.filter { it.userId == user.id }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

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

    private val _preferredCurrency = MutableStateFlow("USD ($)")
    val preferredCurrency: StateFlow<String> = _preferredCurrency.asStateFlow()

    private val _preferredLanguage = MutableStateFlow("English")
    val preferredLanguage: StateFlow<String> = _preferredLanguage.asStateFlow()

    private val _bookingNotificationsEnabled = MutableStateFlow(true)
    val bookingNotificationsEnabled: StateFlow<Boolean> = _bookingNotificationsEnabled.asStateFlow()

    private val _dealAlertsEnabled = MutableStateFlow(true)
    val dealAlertsEnabled: StateFlow<Boolean> = _dealAlertsEnabled.asStateFlow()

    val savedListings: StateFlow<List<Listing>> = combine(
        repository.listings,
        repository.savedListingIds,
    ) { all, savedIds ->
        all.filter { it.id in savedIds }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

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
        repository.bookings,
        searchFiltersFlow,
        _selectedTypes,
        _maxPriceUsd,
    ) { _, _, filters, types, maxPrice ->
        val finalFilters = filters.copy(
            maxPriceUsd = maxPrice,
            selectedTypes = types,
        )
        repository.searchAvailableListings(finalFilters)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = repository.searchAvailableListings(
            SearchFilters(
                checkInDate = _checkInDate.value,
                checkOutDate = _checkOutDate.value,
                guests = _guestsCount.value,
                maxPriceUsd = _maxPriceUsd.value,
            )
        ),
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

    fun resetSearchFilters() {
        _cityQuery.value = ""
        _selectedCity.value = "All"
        _selectedTypes.value = emptySet()
        _maxPriceUsd.value = 300
        _guestsCount.value = 2
    }

    fun toggleSavedListing(listingId: String) {
        viewModelScope.launch {
            repository.toggleSavedListing(listingId)
        }
    }

    fun addReview(
        listingId: String,
        rating: Double,
        comment: String,
        onResult: (Result<Review>) -> Unit = {},
    ) {
        viewModelScope.launch {
            val result = repository.addReview(
                listingId = listingId,
                rating = rating,
                comment = comment,
            )
            onResult(result)
        }
    }

    fun getListingById(listingId: String): Listing? {
        return repository.getListingById(listingId)
    }

    fun isRoomAvailable(
        listingId: String,
        roomId: String,
        checkIn: LocalDate = _checkInDate.value,
        checkOut: LocalDate = _checkOutDate.value,
    ): Boolean {
        return repository.isRoomAvailable(listingId, roomId, checkIn, checkOut)
    }

    fun createInstantBooking(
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
        onResult: (Result<Booking>) -> Unit,
    ) {
        viewModelScope.launch {
            val result = repository.createInstantBooking(
                listingId = listingId,
                checkIn = checkIn,
                checkOut = checkOut,
                guestsCount = guestsCount,
                roomId = roomId,
                roomName = roomName,
                roomPriceUsd = roomPriceUsd,
                guestName = guestName,
                guestEmail = guestEmail,
                guestPhone = guestPhone,
                specialRequests = specialRequests,
            )
            onResult(result)
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            repository.cancelBooking(bookingId)
        }
    }

    fun toggleListingAvailability(listingId: String, available: Boolean) {
        viewModelScope.launch {
            repository.toggleListingAvailability(listingId, available)
        }
    }

    fun saveListing(listing: Listing, onResult: (Result<Listing>) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.saveListing(listing)
            onResult(result)
        }
    }

    fun deleteListing(listingId: String, onResult: (Result<Unit>) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.deleteListing(listingId)
            onResult(result)
        }
    }

    fun seedStarterListingsIfEmpty(onResult: (Result<Int>) -> Unit = {}) {
        viewModelScope.launch {
            val firebaseRepo = repository as? FirebaseStayEaseRepository
            if (firebaseRepo != null) {
                onResult(firebaseRepo.seedInitialListingsIfEmpty())
            } else {
                onResult(Result.success(0))
            }
        }
    }

    fun updateUserProfile(
        name: String,
        phone: String,
        city: String,
        bio: String,
        onResult: (Result<User>) -> Unit = {},
    ) {
        viewModelScope.launch {
            val result = repository.updateUserProfile(
                name = name,
                phone = phone,
                city = city,
                bio = bio,
            )
            onResult(result)
        }
    }

    fun onPreferredCurrencyChanged(currency: String) {
        _preferredCurrency.value = currency
    }

    fun onPreferredLanguageChanged(language: String) {
        _preferredLanguage.value = language
    }

    fun onBookingNotificationsToggled(enabled: Boolean) {
        _bookingNotificationsEnabled.value = enabled
    }

    fun onDealAlertsToggled(enabled: Boolean) {
        _dealAlertsEnabled.value = enabled
    }

    fun signOut() {
        repository.signOut()
    }
}
