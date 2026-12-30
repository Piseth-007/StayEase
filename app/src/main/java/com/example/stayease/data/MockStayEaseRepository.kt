package com.example.stayease.data

import com.example.stayease.R
import com.example.stayease.model.Booking
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.model.Review
import com.example.stayease.model.RoomOption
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

    private val _savedListingIds = MutableStateFlow<Set<String>>(emptySet())
    override val savedListingIds: StateFlow<Set<String>> = _savedListingIds.asStateFlow()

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

    override suspend fun signInWithGoogle(idToken: String): Result<User> {
        _currentUser.value = demoTraveller
        return Result.success(demoTraveller)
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

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        return Result.success(Unit)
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

    override fun isRoomAvailable(
        listingId: String,
        roomId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
    ): Boolean {
        if (!checkOut.isAfter(checkIn)) return false
        val listing = getListingById(listingId) ?: return false
        if (!listing.isAvailable) return false
        val room = listing.effectiveRooms.firstOrNull { it.id == roomId } ?: return false
        if (!room.isAvailable) return false

        val hasOverlap = _bookings.value.any { booking ->
            booking.listingId == listingId &&
                booking.status == BookingStatus.CONFIRMED &&
                (booking.roomId.isBlank() || booking.roomId == roomId) &&
                datesOverlap(checkIn, checkOut, booking.checkInDate, booking.checkOutDate)
        }
        return !hasOverlap
    }

    override fun isListingAvailable(
        listingId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
    ): Boolean {
        if (!checkOut.isAfter(checkIn)) return false
        val listing = getListingById(listingId) ?: return false
        if (!listing.isAvailable) return false

        return listing.availableRooms.any { room ->
            isRoomAvailable(listingId, room.id, checkIn, checkOut)
        }
    }

    override fun searchAvailableListings(filters: SearchFilters): List<Listing> {
        val query = filters.cityQuery.trim().lowercase()
        return _listings.value.filter { listing ->
            val matchesCityOrTitle = query.isEmpty() ||
                listing.city.lowercase().contains(query) ||
                listing.address.lowercase().contains(query) ||
                listing.title.lowercase().contains(query)
            val matchesType = filters.selectedTypes.isEmpty() || listing.type in filters.selectedTypes
            val matchesRating = listing.rating >= filters.minRating
            val hasMatchingRoom = listing.isAvailable && listing.availableRooms.any { room ->
                room.maxGuests >= filters.guests &&
                    room.pricePerNightUsd <= filters.maxPriceUsd &&
                    isRoomAvailable(listing.id, room.id, filters.checkInDate, filters.checkOutDate)
            }

            matchesCityOrTitle && matchesType && matchesRating && hasMatchingRoom
        }.sortedByDescending { it.rating }
    }

    override suspend fun toggleSavedListing(listingId: String): Result<Unit> {
        _savedListingIds.update { current ->
            if (listingId in current) current - listingId else current + listingId
        }
        return Result.success(Unit)
    }

    override suspend fun addReview(
        listingId: String,
        rating: Double,
        comment: String,
    ): Result<Review> {
        val cleanComment = comment.trim()
        if (cleanComment.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter a review comment."))
        }
        val clampedRating = rating.coerceIn(1.0, 5.0)
        val author = _currentUser.value?.name?.takeIf { it.isNotBlank() } ?: "Guest Traveller"
        val review = Review(
            id = "rev-${UUID.randomUUID().toString().take(8)}",
            authorName = author,
            rating = clampedRating,
            comment = cleanComment,
            dateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM yyyy")),
            verifiedStay = _currentUser.value != null,
        )
        _listings.update { list ->
            list.map { listing ->
                if (listing.id == listingId) {
                    val updatedReviews = listOf(review) + listing.reviews
                    val updatedAverage = updatedReviews.map { it.rating }.average()
                    listing.copy(
                        reviews = updatedReviews,
                        rating = updatedAverage,
                    )
                } else {
                    listing
                }
            }
        }
        return Result.success(review)
    }

    override suspend fun createInstantBooking(
        listingId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
        guestsCount: Int,
        roomId: String,
        roomName: String,
        roomPriceUsd: Int?,
        guestName: String?,
        guestEmail: String?,
        guestPhone: String,
        specialRequests: String,
    ): Result<Booking> {
        val currentUser = _currentUser.value
        val resolvedGuestName = guestName?.trim()?.takeIf { it.isNotBlank() }
            ?: currentUser?.name
            ?: return Result.failure(IllegalArgumentException("Please enter your full name."))
        val resolvedGuestEmail = guestEmail?.trim()?.takeIf { it.isNotBlank() }
            ?: currentUser?.email
            ?: return Result.failure(IllegalArgumentException("Please enter your email address."))

        val listing = getListingById(listingId)
            ?: return Result.failure(IllegalArgumentException("Listing not found."))
        val selectedRoom = listing.effectiveRooms.firstOrNull { it.id == roomId }
            ?: listing.availableRooms.firstOrNull()

        if (!checkOut.isAfter(checkIn)) {
            return Result.failure(IllegalArgumentException("Check-out date must be after check-in date."))
        }
        val effectiveMaxGuests = selectedRoom?.maxGuests ?: listing.maxGuests
        if (guestsCount > effectiveMaxGuests) {
            return Result.failure(
                IllegalArgumentException("This room accommodates up to $effectiveMaxGuests guests.")
            )
        }
        if (selectedRoom != null && !selectedRoom.isAvailable) {
            return Result.failure(IllegalStateException("This room is currently sold out."))
        }

        // Room-level overlap check when roomId is present; otherwise listing-level
        val hasOverlap = _bookings.value.any { booking ->
            booking.listingId == listingId &&
                booking.status == BookingStatus.CONFIRMED &&
                (roomId.isBlank() || booking.roomId.isBlank() || booking.roomId == roomId) &&
                datesOverlap(checkIn, checkOut, booking.checkInDate, booking.checkOutDate)
        }
        if (hasOverlap) {
            return Result.failure(
                IllegalStateException("Sorry, those dates are already booked for this room. Please choose another room or dates.")
            )
        }

        val effectivePrice = roomPriceUsd ?: selectedRoom?.pricePerNightUsd ?: listing.pricePerNightUsd
        val effectiveRoomId = selectedRoom?.id ?: roomId
        val effectiveRoomName = roomName.ifBlank { selectedRoom?.name ?: "Standard Room" }
        val nights = calculateNights(checkIn, checkOut)
        val totalUsd = nights * effectivePrice
        val refCode = "SE-" + UUID.randomUUID().toString().uppercase().take(6)
        val booking = Booking(
            id = "booking-${UUID.randomUUID().toString().take(8)}",
            referenceCode = refCode,
            listingId = listing.id,
            listingTitle = listing.title,
            listingCity = listing.city,
            listingPhotoUrl = selectedRoom?.photoResId?.takeIf { it != 0 } ?: listing.photoUrls.firstOrNull() ?: 0,
            listingPhotoUri = selectedRoom?.photoUri ?: listing.customPhotoUris.firstOrNull(),
            listingType = listing.type,
            roomId = effectiveRoomId,
            roomName = effectiveRoomName,
            userId = currentUser?.id ?: "guest-${UUID.randomUUID().toString().take(6)}",
            guestName = resolvedGuestName,
            guestEmail = resolvedGuestEmail,
            guestPhone = guestPhone.trim(),
            specialRequests = specialRequests.trim(),
            checkInDate = checkIn,
            checkOutDate = checkOut,
            guestsCount = guestsCount,
            pricePerNightUsd = effectivePrice,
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
            listing.copy(
                id = "listing-${UUID.randomUUID().toString().take(8)}",
                isNew = true,
            )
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

    override suspend fun deleteListing(listingId: String): Result<Unit> {
        _listings.update { list -> list.filterNot { it.id == listingId } }
        return Result.success(Unit)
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
                isFeatured = true,
                discountPercent = 20,
                rooms = listOf(
                    RoomOption(
                        id = "stay-pp-1-deluxe",
                        name = "Deluxe River View King",
                        bedConfig = "1 King Bed",
                        maxGuests = 2,
                        sizeSqm = 32,
                        pricePerNightUsd = 58,
                        amenities = listOf("River View", "Private Balcony", "Free Breakfast"),
                        photoResId = R.drawable.stay_room_city_view,
                        isAvailable = true,
                    ),
                    RoomOption(
                        id = "stay-pp-1-twin",
                        name = "Superior Twin Balcony",
                        bedConfig = "2 Single Beds",
                        maxGuests = 2,
                        sizeSqm = 30,
                        pricePerNightUsd = 64,
                        amenities = listOf("City View", "Work Desk", "Free Breakfast"),
                        photoResId = R.drawable.stay_room_balcony,
                        isAvailable = true,
                    ),
                    RoomOption(
                        id = "stay-pp-1-suite",
                        name = "Mekong Rooftop Suite",
                        bedConfig = "1 King Bed + Sofa Bed",
                        maxGuests = 4,
                        sizeSqm = 52,
                        pricePerNightUsd = 96,
                        amenities = listOf("Panoramic View", "Bathtub", "Airport Pickup"),
                        photoResId = R.drawable.stay_suite_romantic,
                        isAvailable = true,
                    ),
                ),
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
                isFeatured = true,
                isNew = true,
                rooms = listOf(
                    RoomOption(
                        id = "stay-sr-1-garden",
                        name = "Lotus Garden Wooden Room",
                        bedConfig = "1 Queen Bed",
                        maxGuests = 2,
                        sizeSqm = 26,
                        pricePerNightUsd = 26,
                        amenities = listOf("Garden Patio", "Home Breakfast", "Free Bicycles"),
                        photoResId = R.drawable.stay_room_wood_headboard,
                        isAvailable = true,
                    ),
                    RoomOption(
                        id = "stay-sr-1-family",
                        name = "Khmer Heritage Triple Room",
                        bedConfig = "1 King + 1 Single Bed",
                        maxGuests = 3,
                        sizeSqm = 36,
                        pricePerNightUsd = 38,
                        amenities = listOf("Private Terrace", "Air Conditioning", "Home Breakfast"),
                        photoResId = R.drawable.stay_room_art,
                        isAvailable = true,
                    ),
                ),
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
                discountPercent = 15,
                rooms = listOf(
                    RoomOption(
                        id = "stay-kp-1-balcony",
                        name = "Riverside Balcony Room",
                        bedConfig = "1 Queen Bed",
                        maxGuests = 2,
                        sizeSqm = 28,
                        pricePerNightUsd = 34,
                        amenities = listOf("River View", "Balcony", "Free Kayaks"),
                        photoResId = R.drawable.stay_room_balcony,
                        isAvailable = true,
                    ),
                    RoomOption(
                        id = "stay-kp-1-bungalow",
                        name = "Bokor Sunset Family Bungalow",
                        bedConfig = "2 Queen Beds",
                        maxGuests = 4,
                        sizeSqm = 44,
                        pricePerNightUsd = 54,
                        amenities = listOf("Sunset Deck", "Private Hammock", "Free Kayaks"),
                        photoResId = R.drawable.stay_restaurant,
                        isAvailable = true,
                    ),
                ),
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
                isNew = true,
                rooms = listOf(
                    RoomOption(
                        id = "stay-pp-2-studio",
                        name = "Courtyard Studio Queen",
                        bedConfig = "1 Queen Bed",
                        maxGuests = 2,
                        sizeSqm = 25,
                        pricePerNightUsd = 32,
                        amenities = listOf("Fast Fiber Wi-Fi", "Work Desk", "24h Check-in"),
                        photoResId = R.drawable.stay_room_city_view,
                        isAvailable = true,
                    ),
                    RoomOption(
                        id = "stay-pp-2-loft",
                        name = "BKK1 Quiet Terrace Loft",
                        bedConfig = "1 King Bed",
                        maxGuests = 2,
                        sizeSqm = 34,
                        pricePerNightUsd = 46,
                        amenities = listOf("Private Terrace", "Espresso Bar", "Work Desk"),
                        photoResId = R.drawable.stay_room_art,
                        isAvailable = true,
                    ),
                ),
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
                isFeatured = true,
                discountPercent = 18,
                rooms = listOf(
                    RoomOption(
                        id = "stay-sr-2-lagoon",
                        name = "Lagoon Pool View Deluxe",
                        bedConfig = "1 King Bed",
                        maxGuests = 2,
                        sizeSqm = 42,
                        pricePerNightUsd = 92,
                        amenities = listOf("Pool View", "Buffet Breakfast", "Spa Access"),
                        photoResId = R.drawable.stay_pool_loungers,
                        isAvailable = true,
                    ),
                    RoomOption(
                        id = "stay-sr-2-villa",
                        name = "Royal Frangipani Pool Villa",
                        bedConfig = "1 King + 1 Queen Bed",
                        maxGuests = 4,
                        sizeSqm = 78,
                        pricePerNightUsd = 148,
                        amenities = listOf("Private Plunge Pool", "Butler Service", "Airport Transfer"),
                        photoResId = R.drawable.stay_suite_romantic,
                        isAvailable = true,
                    ),
                    RoomOption(
                        id = "stay-sr-2-pavilion",
                        name = "Angkor Presidential Pavilion",
                        bedConfig = "2 King Beds",
                        maxGuests = 4,
                        sizeSqm = 110,
                        pricePerNightUsd = 210,
                        amenities = listOf("Private Spa", "Garden Deck", "VIP Lounge"),
                        photoResId = R.drawable.stay_lobby_reception,
                        isAvailable = false,
                    ),
                ),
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
                isNew = true,
                discountPercent = 10,
                rooms = listOf(
                    RoomOption(
                        id = "stay-kep-1-sea",
                        name = "Sea Breeze Double Room",
                        bedConfig = "1 Queen Bed",
                        maxGuests = 2,
                        sizeSqm = 26,
                        pricePerNightUsd = 29,
                        amenities = listOf("Sea Breeze Terrace", "Free Parking", "Free Wi-Fi"),
                        photoResId = R.drawable.stay_room_balcony,
                        isAvailable = true,
                    ),
                    RoomOption(
                        id = "stay-kep-1-family",
                        name = "Coastal Family Suite",
                        bedConfig = "2 Queen + 1 Single Bed",
                        maxGuests = 5,
                        sizeSqm = 48,
                        pricePerNightUsd = 49,
                        amenities = listOf("BBQ Garden", "Family Space", "Free Parking"),
                        photoResId = R.drawable.stay_pool_loungers,
                        isAvailable = true,
                    ),
                ),
                reviews = listOf(
                    Review("rev-8", "Malis P.", 4.6, "Right next to the crab market! Host gave us fresh Kampot pepper tips.", "Oct 2026"),
                ),
            ),
        )

        private fun seedBookings(): List<Booking> {
            val today = LocalDate.now()
            val labelFmt = DateTimeFormatter.ofPattern("dd MMM yyyy")
            fun monthStart(monthsAgo: Long, dayOfMonth: Int): LocalDate {
                val ym = today.minusMonths(monthsAgo)
                return ym.withDayOfMonth(dayOfMonth.coerceAtMost(ym.lengthOfMonth()))
            }

            return listOf(
                // Upcoming confirmed bookings (current / next month)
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
                    createdAtLabel = today.minusDays(1).format(labelFmt),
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
                    createdAtLabel = today.format(labelFmt),
                ),
                // This month completed booking (past dates so upcoming search stays open)
                Booking(
                    id = "booking-seed-3",
                    referenceCode = "SE-5120SR",
                    listingId = "stay-sr-2",
                    listingTitle = "Royal Heritage Resort & Spa",
                    listingCity = "Siem Reap",
                    listingPhotoUrl = R.drawable.stay_suite_romantic,
                    listingType = StayType.HOTEL,
                    userId = "user-traveller-3",
                    guestName = "Claire Martin",
                    guestEmail = "claire.m@travel.eu",
                    checkInDate = today.minusDays(6),
                    checkOutDate = today.minusDays(3),
                    guestsCount = 2,
                    pricePerNightUsd = 92,
                    totalNights = 3,
                    totalPriceUsd = 276,
                    status = BookingStatus.CONFIRMED,
                    createdAtLabel = today.minusDays(9).format(labelFmt),
                ),
                // 1 month ago
                Booking(
                    id = "booking-seed-4",
                    referenceCode = "SE-7301PP",
                    listingId = "stay-pp-1",
                    listingTitle = "Mekong Breeze Boutique Hotel",
                    listingCity = "Phnom Penh",
                    listingPhotoUrl = R.drawable.stay_rooftop_pool,
                    listingType = StayType.HOTEL,
                    userId = "user-traveller-4",
                    guestName = "Lucas Tan",
                    guestEmail = "lucas.t@mail.sg",
                    checkInDate = monthStart(1, 8),
                    checkOutDate = monthStart(1, 12),
                    guestsCount = 2,
                    pricePerNightUsd = 58,
                    totalNights = 4,
                    totalPriceUsd = 232,
                    status = BookingStatus.CONFIRMED,
                    createdAtLabel = monthStart(1, 5).format(labelFmt),
                ),
                Booking(
                    id = "booking-seed-5",
                    referenceCode = "SE-7309KP",
                    listingId = "stay-kp-1",
                    listingTitle = "Kampot Riverfront Guesthouse",
                    listingCity = "Kampot",
                    listingPhotoUrl = R.drawable.stay_room_balcony,
                    listingType = StayType.GUESTHOUSE,
                    userId = "user-traveller-5",
                    guestName = "Nary Sok",
                    guestEmail = "nary.sok@gmail.com",
                    checkInDate = monthStart(1, 17),
                    checkOutDate = monthStart(1, 20),
                    guestsCount = 3,
                    pricePerNightUsd = 34,
                    totalNights = 3,
                    totalPriceUsd = 102,
                    status = BookingStatus.CONFIRMED,
                    createdAtLabel = monthStart(1, 14).format(labelFmt),
                ),
                // 2 months ago
                Booking(
                    id = "booking-seed-6",
                    referenceCode = "SE-6421SR",
                    listingId = "stay-sr-2",
                    listingTitle = "Royal Heritage Resort & Spa",
                    listingCity = "Siem Reap",
                    listingPhotoUrl = R.drawable.stay_suite_romantic,
                    listingType = StayType.HOTEL,
                    userId = "user-traveller-6",
                    guestName = "Rithy Heng",
                    guestEmail = "rithy.h@khmail.com",
                    checkInDate = monthStart(2, 6),
                    checkOutDate = monthStart(2, 9),
                    guestsCount = 2,
                    pricePerNightUsd = 92,
                    totalNights = 3,
                    totalPriceUsd = 276,
                    status = BookingStatus.CONFIRMED,
                    createdAtLabel = monthStart(2, 3).format(labelFmt),
                ),
                Booking(
                    id = "booking-seed-7",
                    referenceCode = "SE-6455KEP",
                    listingId = "stay-kep-1",
                    listingTitle = "Kep Sea Breeze Homestay",
                    listingCity = "Kep",
                    listingPhotoUrl = R.drawable.stay_pool_loungers,
                    listingType = StayType.HOMESTAY,
                    userId = "user-traveller-7",
                    guestName = "Malis Prak",
                    guestEmail = "malis.p@gmail.com",
                    checkInDate = monthStart(2, 18),
                    checkOutDate = monthStart(2, 22),
                    guestsCount = 4,
                    pricePerNightUsd = 29,
                    totalNights = 4,
                    totalPriceUsd = 116,
                    status = BookingStatus.CONFIRMED,
                    createdAtLabel = monthStart(2, 15).format(labelFmt),
                ),
                // 3 months ago
                Booking(
                    id = "booking-seed-8",
                    referenceCode = "SE-5902PP",
                    listingId = "stay-pp-2",
                    listingTitle = "BKK1 Courtyard Guesthouse",
                    listingCity = "Phnom Penh",
                    listingPhotoUrl = R.drawable.stay_room_city_view,
                    listingType = StayType.GUESTHOUSE,
                    userId = "user-traveller-8",
                    guestName = "Sophea Lim",
                    guestEmail = "sophea.l@mail.com",
                    checkInDate = monthStart(3, 10),
                    checkOutDate = monthStart(3, 15),
                    guestsCount = 2,
                    pricePerNightUsd = 32,
                    totalNights = 5,
                    totalPriceUsd = 160,
                    status = BookingStatus.CONFIRMED,
                    createdAtLabel = monthStart(3, 7).format(labelFmt),
                ),
                Booking(
                    id = "booking-seed-9",
                    referenceCode = "SE-5918SR",
                    listingId = "stay-sr-1",
                    listingTitle = "Angkor Lotus Garden Homestay",
                    listingCity = "Siem Reap",
                    listingPhotoUrl = R.drawable.stay_room_wood_headboard,
                    listingType = StayType.HOMESTAY,
                    userId = "user-traveller-9",
                    guestName = "Kenji Sato",
                    guestEmail = "kenji.s@jp-mail.jp",
                    checkInDate = monthStart(3, 21),
                    checkOutDate = monthStart(3, 24),
                    guestsCount = 2,
                    pricePerNightUsd = 26,
                    totalNights = 3,
                    totalPriceUsd = 78,
                    status = BookingStatus.CANCELLED,
                    createdAtLabel = monthStart(3, 18).format(labelFmt),
                ),
                // 4 months ago
                Booking(
                    id = "booking-seed-10",
                    referenceCode = "SE-4820SR",
                    listingId = "stay-sr-2",
                    listingTitle = "Royal Heritage Resort & Spa",
                    listingCity = "Siem Reap",
                    listingPhotoUrl = R.drawable.stay_suite_romantic,
                    listingType = StayType.HOTEL,
                    userId = "user-traveller-10",
                    guestName = "Hannah Brooks",
                    guestEmail = "hannah.b@ukmail.co.uk",
                    checkInDate = monthStart(4, 12),
                    checkOutDate = monthStart(4, 15),
                    guestsCount = 3,
                    pricePerNightUsd = 92,
                    totalNights = 3,
                    totalPriceUsd = 276,
                    status = BookingStatus.CONFIRMED,
                    createdAtLabel = monthStart(4, 9).format(labelFmt),
                ),
                // 5 months ago
                Booking(
                    id = "booking-seed-11",
                    referenceCode = "SE-3910PP",
                    listingId = "stay-pp-1",
                    listingTitle = "Mekong Breeze Boutique Hotel",
                    listingCity = "Phnom Penh",
                    listingPhotoUrl = R.drawable.stay_rooftop_pool,
                    listingType = StayType.HOTEL,
                    userId = "user-traveller-11",
                    guestName = "Dara Pich",
                    guestEmail = "dara.p@gmail.com",
                    checkInDate = monthStart(5, 9),
                    checkOutDate = monthStart(5, 12),
                    guestsCount = 2,
                    pricePerNightUsd = 58,
                    totalNights = 3,
                    totalPriceUsd = 174,
                    status = BookingStatus.CONFIRMED,
                    createdAtLabel = monthStart(5, 6).format(labelFmt),
                ),
                Booking(
                    id = "booking-seed-12",
                    referenceCode = "SE-3944KP",
                    listingId = "stay-kp-1",
                    listingTitle = "Kampot Riverfront Guesthouse",
                    listingCity = "Kampot",
                    listingPhotoUrl = R.drawable.stay_room_balcony,
                    listingType = StayType.GUESTHOUSE,
                    userId = "user-traveller-12",
                    guestName = "Elena Rossi",
                    guestEmail = "elena.r@travel.it",
                    checkInDate = monthStart(5, 20),
                    checkOutDate = monthStart(5, 22),
                    guestsCount = 2,
                    pricePerNightUsd = 34,
                    totalNights = 2,
                    totalPriceUsd = 68,
                    status = BookingStatus.CONFIRMED,
                    createdAtLabel = monthStart(5, 17).format(labelFmt),
                ),
            )
        }
    }
}
