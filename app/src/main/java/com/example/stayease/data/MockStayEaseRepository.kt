package com.example.stayease.data

import com.example.stayease.R
import com.example.stayease.model.Booking
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.model.Review
import com.example.stayease.model.SearchFilters
import com.example.stayease.model.StayType
import com.example.stayease.model.User
import com.example.stayease.model.UserRole
import com.example.stayease.model.calculateNights
import com.example.stayease.model.datesOverlap
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MockStayEaseRepository : StayEaseRepository {

    private val demoTraveller = User(
        id = "user-traveller-1",
        name = "Sokha Chan",
        email = "traveller@stayease.kh",
        role = UserRole.TRAVELLER,
        phone = "+855 12 345 678",
        city = "Phnom Penh, Cambodia",
        memberSince = "2025",
        bio = "Weekend explorer discovering boutique stays across Cambodia.",
    )

    private val demoAdmin = User(
        id = "user-admin-1",
        name = "Sal (StayEase Admin)",
        email = "admin@stayease.kh",
        role = UserRole.ADMIN,
        phone = "+855 10 888 999",
        city = "Siem Reap, Cambodia",
        memberSince = "2024",
        bio = "StayEase hospitality partner & inventory manager.",
    )

    private val registeredUsers = mutableListOf(
        demoTraveller to "123456",
        demoAdmin to "admin123",
    )

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _listings = MutableStateFlow(seedListings())
    override val listings: StateFlow<List<Listing>> = _listings.asStateFlow()

    private val _bookings = MutableStateFlow(seedBookings())
    override val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    override suspend fun signIn(email: String, password: String): Result<User> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter both email and password."))
        }

        val existing = registeredUsers.firstOrNull { (user, pwd) ->
            user.email.equals(cleanEmail, ignoreCase = true) && pwd == password
        }
        if (existing != null) {
            _currentUser.value = existing.first
            return Result.success(existing.first)
        }

        // Convenience: allow any email containing "admin" with non-empty password for demo evaluation
        if (cleanEmail == "admin@stayease.kh") {
            return Result.failure(IllegalArgumentException("Invalid admin password. Try 'admin123' or tap Demo Admin."))
        }

        val inferredName = cleanEmail.substringBefore("@")
            .replace(".", " ")
            .replaceFirstChar { it.uppercase() }
        val newUser = User(
            id = "user-${UUID.randomUUID().toString().take(8)}",
            name = inferredName.ifBlank { "Traveller" },
            email = cleanEmail,
            role = UserRole.TRAVELLER,
        )
        registeredUsers.add(newUser to password)
        _currentUser.value = newUser
        return Result.success(newUser)
    }

    override suspend fun registerTraveller(
        name: String,
        email: String,
        password: String,
    ): Result<User> {
        val cleanEmail = email.trim().lowercase()
        if (name.isBlank() || cleanEmail.isBlank() || password.length < 6) {
            return Result.failure(
                IllegalArgumentException("Enter your name, email, and a password of at least 6 characters.")
            )
        }
        if (registeredUsers.any { it.first.email.equals(cleanEmail, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("An account with this email already exists."))
        }
        val user = User(
            id = "user-${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            email = cleanEmail,
            role = UserRole.TRAVELLER,
        )
        registeredUsers.add(user to password)
        _currentUser.value = user
        return Result.success(user)
    }

    override suspend fun signInDemo(role: UserRole): User {
        val targetEmail = if (role == UserRole.ADMIN) demoAdmin.email else demoTraveller.email
        val user = registeredUsers.firstOrNull { it.first.email == targetEmail }?.first
            ?: if (role == UserRole.ADMIN) demoAdmin else demoTraveller
        _currentUser.value = user
        return user
    }

    override suspend fun updateUserProfile(
        name: String,
        phone: String,
        city: String,
        bio: String,
    ): Result<User> {
        val current = _currentUser.value
            ?: return Result.failure(IllegalStateException("Please sign in to update your profile."))
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Display name cannot be empty."))
        }
        val updated = current.copy(
            name = cleanName,
            phone = phone.trim(),
            city = city.trim().ifBlank { "Phnom Penh, Cambodia" },
            bio = bio.trim(),
        )
        val idx = registeredUsers.indexOfFirst { it.first.id == current.id }
        if (idx >= 0) {
            registeredUsers[idx] = updated to registeredUsers[idx].second
        }
        _currentUser.value = updated
        return Result.success(updated)
    }

    override fun signOut() {
        _currentUser.value = null
    }

    override fun getListingById(id: String): Listing? {
        return _listings.value.firstOrNull { it.id == id }
    }

    override fun isListingAvailable(
        listingId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
    ): Boolean {
        if (!checkOut.isAfter(checkIn)) return false
        val listing = getListingById(listingId) ?: return false
        if (!listing.isAvailable) return false

        val hasOverlap = _bookings.value.any { booking ->
            booking.listingId == listingId &&
                    booking.status == BookingStatus.CONFIRMED &&
                    datesOverlap(checkIn, checkOut, booking.checkInDate, booking.checkOutDate)
        }
        return !hasOverlap
    }

    override fun searchAvailableListings(filters: SearchFilters): List<Listing> {
        val query = filters.cityQuery.trim().lowercase()
        return _listings.value.filter { listing ->
            val matchesCityOrTitle = query.isEmpty() ||
                    listing.city.lowercase().contains(query) ||
                    listing.title.lowercase().contains(query)
            val matchesGuests = listing.maxGuests >= filters.guests
            val matchesPrice = listing.pricePerNightUsd <= filters.maxPriceUsd
            val matchesType = filters.selectedTypes.isEmpty() || listing.type in filters.selectedTypes
            val matchesRating = listing.rating >= filters.minRating
            val matchesDates = isListingAvailable(listing.id, filters.checkInDate, filters.checkOutDate)

            matchesCityOrTitle && matchesGuests && matchesPrice && matchesType && matchesRating && matchesDates
        }.sortedByDescending { it.rating }
    }

    override suspend fun createInstantBooking(
        listingId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
        guestsCount: Int,
    ): Result<Booking> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Please sign in to complete a booking."))
        val listing = getListingById(listingId)
            ?: return Result.failure(IllegalArgumentException("Listing not found."))

        if (!checkOut.isAfter(checkIn)) {
            return Result.failure(IllegalArgumentException("Check-out date must be after check-in date."))
        }
        if (guestsCount > listing.maxGuests) {
            return Result.failure(
                IllegalArgumentException("This stay accommodates up to ${listing.maxGuests} guests.")
            )
        }
        if (!isListingAvailable(listingId, checkIn, checkOut)) {
            return Result.failure(
                IllegalStateException("Sorry, those dates are unavailable or already booked. Please choose different dates.")
            )
        }

        val nights = calculateNights(checkIn, checkOut)
        val totalUsd = nights * listing.pricePerNightUsd
        val refCode = "SE-" + UUID.randomUUID().toString().uppercase().take(6)
        val booking = Booking(
            id = "booking-${UUID.randomUUID().toString().take(8)}",
            referenceCode = refCode,
            listingId = listing.id,
            listingTitle = listing.title,
            listingCity = listing.city,
            listingPhotoUrl = listing.photoUrls.firstOrNull() ?: 0,
            listingPhotoUri = listing.customPhotoUris.firstOrNull(),
            listingType = listing.type,
            userId = user.id,
            guestName = user.name,
            guestEmail = user.email,
            checkInDate = checkIn,
            checkOutDate = checkOut,
            guestsCount = guestsCount,
            pricePerNightUsd = listing.pricePerNightUsd,
            totalNights = nights,
            totalPriceUsd = totalUsd,
            status = BookingStatus.CONFIRMED,
            createdAtLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
        )

        _bookings.update { current -> listOf(booking) + current }
        return Result.success(booking)
    }

    override suspend fun cancelBooking(bookingId: String): Result<Unit> {
        val existing = _bookings.value.firstOrNull { it.id == bookingId }
            ?: return Result.failure(IllegalArgumentException("Booking not found."))
        if (existing.status == BookingStatus.CANCELLED) {
            return Result.success(Unit)
        }
        _bookings.update { list ->
            list.map { if (it.id == bookingId) it.copy(status = BookingStatus.CANCELLED) else it }
        }
        return Result.success(Unit)
    }

    override suspend fun saveListing(listing: Listing): Result<Listing> {
        if (listing.title.isBlank() || listing.city.isBlank()) {
            return Result.failure(IllegalArgumentException("Listing title and city are required."))
        }
        if (listing.pricePerNightUsd <= 0) {
            return Result.failure(IllegalArgumentException("Price per night must be greater than $0."))
        }

        val normalized = if (listing.id.isBlank()) {
            listing.copy(id = "listing-${UUID.randomUUID().toString().take(8)}")
        } else {
            listing
        }

        _listings.update { current ->
            val index = current.indexOfFirst { it.id == normalized.id }
            if (index >= 0) {
                current.toMutableList().also { it[index] = normalized }
            } else {
                listOf(normalized) + current
            }
        }
        return Result.success(normalized)
    }

    override suspend fun toggleListingAvailability(listingId: String, available: Boolean) {
        _listings.update { list ->
            list.map { if (it.id == listingId) it.copy(isAvailable = available) else it }
        }
    }

    companion object {
        val shared = MockStayEaseRepository()

        fun sampleListings(): List<Listing> = seedListings()
        fun sampleBookings(): List<Booking> = seedBookings()

        private fun seedListings(): List<Listing> = listOf(
            Listing(
                id = "stay-pp-1",
                title = "Mekong Breeze Boutique Hotel",
                type = StayType.HOTEL,
                city = "Phnom Penh",
                address = "Sisowath Quay, Daun Penh, Phnom Penh",
                latitude = 11.5681,
                longitude = 104.9317,
                pricePerNightUsd = 58,
                maxGuests = 4,
                rating = 4.8,
                description = "Sunlit boutique hotel overlooking the Tonle Sap & Mekong riverfront, steps away from the Royal Palace and night cafes. Features rooftop plunge pool and complimentary Khmer breakfast.",
                amenities = listOf("Free Wi-Fi", "Rooftop Pool", "Breakfast Included", "Air Conditioning", "Airport Pickup"),
                cancellationPolicy = "Free cancellation up to 24 hours before check-in. Full refund guaranteed.",
                photoUrls = listOf(
                    R.drawable.stay_rooftop_pool,
                    R.drawable.stay_lobby_reception,
                ),
                isAvailable = true,
                hostName = "Dara Hospitality Group",
                reviews = listOf(
                    Review("rev-1", "Vannak K.", 4.9, "Spotless room with a gorgeous sunrise view over the river. Instant check-in!", "Nov 2026"),
                    Review("rev-2", "Claire M.", 4.7, "Loved walking to the Royal Palace and cooling off in the rooftop pool.", "Oct 2026"),
                ),
            ),
            Listing(
                id = "stay-sr-1",
                title = "Angkor Lotus Garden Homestay",
                type = StayType.HOMESTAY,
                city = "Siem Reap",
                address = "Wat Bo Village, Siem Reap",
                latitude = 13.3588,
                longitude = 103.8608,
                pricePerNightUsd = 26,
                maxGuests = 3,
                rating = 4.9,
                description = "Warm family-run wooden Khmer homestay tucked inside a tropical lotus garden. Includes free bicycles for exploring Siem Reap riverside and home-cooked breakfast.",
                amenities = listOf("Free Wi-Fi", "Free Bicycles", "Garden Patio", "Air Conditioning", "Home Breakfast"),
                cancellationPolicy = "Free cancellation up to 48 hours before check-in.",
                photoUrls = listOf(
                    R.drawable.stay_room_wood_headboard,
                    R.drawable.stay_room_art,
                ),
                isAvailable = true,
                hostName = "Sreyneang & Family",
                reviews = listOf(
                    Review("rev-3", "Piseth R.", 5.0, "Sreyneang's family helped arrange our sunrise tuk-tuk to Angkor Wat. Truly felt like home!", "Nov 2026"),
                    Review("rev-4", "Lucas T.", 4.8, "Peaceful garden oasis just 8 minutes walk from Old Market.", "Oct 2026"),
                ),
            ),
            Listing(
                id = "stay-kp-1",
                title = "Kampot Riverfront Guesthouse",
                type = StayType.GUESTHOUSE,
                city = "Kampot",
                address = "Tuek Chhu Road, Kampot Riverbank",
                latitude = 10.6104,
                longitude = 104.1782,
                pricePerNightUsd = 34,
                maxGuests = 4,
                rating = 4.7,
                description = "Relaxed riverside guesthouse facing Bokor Mountain with private wooden balconies, kayak rentals, and sunset deck.",
                amenities = listOf("River View", "Free Kayaks", "Free Wi-Fi", "Scooter Rental", "Sunset Deck"),
                cancellationPolicy = "Free cancellation up to 24 hours before check-in.",
                photoUrls = listOf(
                    R.drawable.stay_room_balcony,
                    R.drawable.stay_restaurant,
                ),
                isAvailable = true,
                hostName = "Borey River Stays",
                reviews = listOf(
                    Review("rev-5", "Nary S.", 4.8, "Watching fireflies and sunset over Bokor Mountain from our balcony was unforgettable.", "Nov 2026"),
                ),
            ),
            Listing(
                id = "stay-pp-2",
                title = "BKK1 Courtyard Guesthouse",
                type = StayType.GUESTHOUSE,
                city = "Phnom Penh",
                address = "Street 306, Boeung Keng Kang 1, Phnom Penh",
                latitude = 11.5515,
                longitude = 104.9255,
                pricePerNightUsd = 32,
                maxGuests = 2,
                rating = 4.5,
                description = "Quiet leafy guesthouse in the heart of BKK1 surrounded by specialty coffee shops, coworking spaces, and local eateries.",
                amenities = listOf("Fast Fiber Wi-Fi", "Work Desk", "Courtyard Cafe", "Air Conditioning", "24h Check-in"),
                cancellationPolicy = "Flexible: cancel anytime up to 12 hours before arrival.",
                photoUrls = listOf(
                    R.drawable.stay_room_city_view,
                    R.drawable.stay_national_museum,
                ),
                isAvailable = true,
                hostName = "Kosal Residence",
                reviews = listOf(
                    Review("rev-6", "Rithy H.", 4.5, "Super fast Wi-Fi and super quiet street in BKK1. Great value.", "Sep 2026"),
                ),
            ),
            Listing(
                id = "stay-sr-2",
                title = "Royal Heritage Resort & Spa",
                type = StayType.HOTEL,
                city = "Siem Reap",
                address = "Charles de Gaulle Blvd, Siem Reap",
                latitude = 13.3725,
                longitude = 103.8601,
                pricePerNightUsd = 92,
                maxGuests = 4,
                rating = 4.9,
                description = "Saltwater lagoon pool surrounded by frangipani trees on the tree-lined avenue leading directly toward Angkor Archaeological Park.",
                amenities = listOf("Saltwater Pool", "Spa & Massage", "Buffet Breakfast", "Free Wi-Fi", "Concierge"),
                cancellationPolicy = "Free cancellation up to 48 hours before check-in.",
                photoUrls = listOf(
                    R.drawable.stay_suite_romantic,
                    R.drawable.stay_pool_loungers,
                ),
                isAvailable = true,
                hostName = "Angkor Heritage Collection",
                reviews = listOf(
                    Review("rev-7", "Sophea L.", 4.9, "Five-star service at a local price. Pool after temple touring is heaven.", "Nov 2026"),
                ),
            ),
            Listing(
                id = "stay-kep-1",
                title = "Kep Sea Breeze Homestay",
                type = StayType.HOMESTAY,
                city = "Kep",
                address = "Crab Market Coastal Road, Kep",
                latitude = 10.4833,
                longitude = 104.3167,
                pricePerNightUsd = 29,
                maxGuests = 5,
                rating = 4.6,
                description = "Breezy coastal homestay 5 minutes from Kep Crab Market and Kep National Park hiking trails. Ideal for families and weekend escapes.",
                amenities = listOf("Sea Breeze Terrace", "Family Rooms", "Free Parking", "Wi-Fi", "BBQ Garden"),
                cancellationPolicy = "Free cancellation up to 24 hours before check-in.",
                photoUrls = listOf(
                    R.drawable.stay_pool_loungers,
                    R.drawable.stay_room_balcony,
                ),
                isAvailable = true,
                hostName = "Channary Homestay",
                reviews = listOf(
                    Review("rev-8", "Malis P.", 4.6, "Right next to the crab market! Host gave us fresh Kampot pepper tips.", "Oct 2026"),
                ),
            ),
        )

        private fun seedBookings(): List<Booking> {
            val today = LocalDate.now()
            return listOf(
                Booking(
                    id = "booking-seed-1",
                    referenceCode = "SE-8824KP",
                    listingId = "stay-sr-1",
                    listingTitle = "Angkor Lotus Garden Homestay",
                    listingCity = "Siem Reap",
                    listingPhotoUrl = R.drawable.stay_room_wood_headboard,
                    listingType = StayType.HOMESTAY,
                    userId = "user-traveller-1",
                    guestName = "Sokha Chan",
                    guestEmail = "traveller@stayease.kh",
                    checkInDate = today.plusDays(10),
                    checkOutDate = today.plusDays(13),
                    guestsCount = 2,
                    pricePerNightUsd = 26,
                    totalNights = 3,
                    totalPriceUsd = 78,
                    status = BookingStatus.CONFIRMED,
                    createdAtLabel = today.minusDays(1).format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                ),
                Booking(
                    id = "booking-seed-2",
                    referenceCode = "SE-4190PP",
                    listingId = "stay-pp-1",
                    listingTitle = "Mekong Breeze Boutique Hotel",
                    listingCity = "Phnom Penh",
                    listingPhotoUrl = R.drawable.stay_rooftop_pool,
                    listingType = StayType.HOTEL,
                    userId = "user-traveller-2",
                    guestName = "Vannak Keo",
                    guestEmail = "vannak@rupp.edu.kh",
                    checkInDate = today.plusDays(6),
                    checkOutDate = today.plusDays(8),
                    guestsCount = 2,
                    pricePerNightUsd = 58,
                    totalNights = 2,
                    totalPriceUsd = 116,
                    status = BookingStatus.CONFIRMED,
                    createdAtLabel = today.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                ),
            )
        }
    }
}
