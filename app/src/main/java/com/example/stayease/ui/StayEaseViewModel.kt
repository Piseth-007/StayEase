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

enum class ExploreSortOption(val label: String) {
    RECOMMENDED("Recommended"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    TOP_RATED("Top Rated"),
    NEWEST("Recently Added"),
}

class StayEaseViewModel(
    val repository: StayEaseRepository = StayEaseRepositoryProvider.repository,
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

    private val _minPriceUsd = MutableStateFlow(0)
    val minPriceUsd: StateFlow<Int> = _minPriceUsd.asStateFlow()

    private val _maxPriceUsd = MutableStateFlow(300)
    val maxPriceUsd: StateFlow<Int> = _maxPriceUsd.asStateFlow()

    private val _selectedAmenities = MutableStateFlow<Set<String>>(emptySet())
    val selectedAmenities: StateFlow<Set<String>> = _selectedAmenities.asStateFlow()

    private val _onlyAvailable = MutableStateFlow(true)
    val onlyAvailable: StateFlow<Boolean> = _onlyAvailable.asStateFlow()

    private val _sortOption = MutableStateFlow(ExploreSortOption.RECOMMENDED)
    val sortOption: StateFlow<ExploreSortOption> = _sortOption.asStateFlow()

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

    private val primarySearchInputs = combine(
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

    private data class ExtraFilterState(
        val types: Set<StayType>,
        val minPrice: Int,
        val maxPrice: Int,
        val amenities: Set<String>,
        val onlyAvailable: Boolean,
        val sortOption: ExploreSortOption,
    )

    private val priceAndAvailabilityInputs = combine(
        _minPriceUsd,
        _maxPriceUsd,
        _onlyAvailable,
        _sortOption,
    ) { minP, maxP, availOnly, sort ->
        Triple(minP..maxP, availOnly, sort)
    }

    private val extraFiltersFlow = combine(
        _selectedTypes,
        _selectedAmenities,
        priceAndAvailabilityInputs,
    ) { types, amenities, (priceRange, availOnly, sort) ->
        ExtraFilterState(
            types = types,
            minPrice = priceRange.first,
            maxPrice = priceRange.last,
            amenities = amenities,
            onlyAvailable = availOnly,
            sortOption = sort,
        )
    }

    val filteredListings: StateFlow<List<Listing>> = combine(
        repository.listings,
        repository.bookings,
        primarySearchInputs,
        extraFiltersFlow,
    ) { allItems, _, filters, extra ->
        val base = if (extra.onlyAvailable) {
            repository.searchAvailableListings(
                filters.copy(
                    maxPriceUsd = extra.maxPrice,
                    selectedTypes = extra.types,
                )
            )
        } else {
            val q = filters.cityQuery.trim().lowercase()
            allItems.filter { listing ->
                val matchesQuery = q.isEmpty() ||
                    listing.city.lowercase().contains(q) ||
                    listing.address.lowercase().contains(q) ||
                    listing.title.lowercase().contains(q)
                val matchesType = extra.types.isEmpty() || listing.type in extra.types
                val startingPrice = listing.effectiveRooms.minOfOrNull { it.pricePerNightUsd }
                    ?: listing.pricePerNightUsd
                val matchesMax = startingPrice <= extra.maxPrice
                matchesQuery && matchesType && matchesMax
            }
        }

        val refined = base.filter { listing ->
            val startingPrice = listing.availableRooms.minOfOrNull { it.pricePerNightUsd }
                ?: listing.pricePerNightUsd
            val matchesMinPrice = startingPrice >= extra.minPrice
            val matchesAmenities = extra.amenities.isEmpty() || extra.amenities.all { required ->
                listing.amenities.any { it.contains(required, ignoreCase = true) }
            }
            matchesMinPrice && matchesAmenities
        }

        when (extra.sortOption) {
            ExploreSortOption.RECOMMENDED -> refined.sortedWith(
                compareByDescending<Listing> { it.isFeatured }.thenByDescending { it.rating }
            )
            ExploreSortOption.PRICE_LOW_HIGH -> refined.sortedBy {
                it.availableRooms.minOfOrNull { r -> r.pricePerNightUsd } ?: it.pricePerNightUsd
            }
            ExploreSortOption.PRICE_HIGH_LOW -> refined.sortedByDescending {
                it.availableRooms.minOfOrNull { r -> r.pricePerNightUsd } ?: it.pricePerNightUsd
            }
            ExploreSortOption.TOP_RATED -> refined.sortedByDescending { it.rating }
            ExploreSortOption.NEWEST -> refined.sortedWith(
                compareByDescending<Listing> { it.isNew }.thenByDescending { it.rating }
            )
        }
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
        if (query.isNotBlank() && _selectedCity.value != "All") {
            _selectedCity.value = "All"
        }
    }

    fun onCitySelected(city: String) {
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

    fun onMinPriceChanged(price: Int) {
        _minPriceUsd.value = price.coerceIn(0, _maxPriceUsd.value)
    }

    fun onMaxPriceChanged(price: Int) {
        val clamped = price.coerceAtLeast(10)
        _maxPriceUsd.value = clamped
        if (_minPriceUsd.value > clamped) {
            _minPriceUsd.value = 0
        }
    }

    fun toggleAmenityFilter(amenity: String) {
        val current = _selectedAmenities.value
        _selectedAmenities.value = if (amenity in current) {
            current - amenity
        } else {
            current + amenity
        }
    }

    fun onOnlyAvailableChanged(enabled: Boolean) {
        _onlyAvailable.value = enabled
    }

    fun onSortOptionChanged(option: ExploreSortOption) {
        _sortOption.value = option
    }

    fun resetSearchFilters() {
        _cityQuery.value = ""
        _selectedCity.value = "All"
        _selectedTypes.value = emptySet()
        _minPriceUsd.value = 0
        _maxPriceUsd.value = 300
        _selectedAmenities.value = emptySet()
        _onlyAvailable.value = true
        _sortOption.value = ExploreSortOption.RECOMMENDED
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
