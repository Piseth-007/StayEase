package com.example.stayease.data.firebase

import android.util.Log
import androidx.core.net.toUri
import com.example.stayease.data.MockStayEaseRepository
import com.example.stayease.data.StayEaseRepository
import com.example.stayease.data.firebase.FirebaseCollections.BookingFields
import com.example.stayease.data.firebase.FirebaseCollections.ListingFields
import com.example.stayease.data.firebase.FirebaseCollections.StoragePaths
import com.example.stayease.data.firebase.FirebaseCollections.UserFields
import com.example.stayease.data.firebase.FirebaseMappers.toBooking
import com.example.stayease.data.firebase.FirebaseMappers.toFirestoreMap
import com.example.stayease.data.firebase.FirebaseMappers.toListing
import com.example.stayease.data.firebase.FirebaseMappers.toSavedListingIds
import com.example.stayease.data.firebase.FirebaseMappers.toUser
import com.example.stayease.model.Booking
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.model.Review
import com.example.stayease.model.SearchFilters
import com.example.stayease.model.User
import com.example.stayease.model.UserRole
import com.example.stayease.model.calculateNights
import com.example.stayease.model.datesOverlap
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storage
import java.io.Closeable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Production Firebase-backed [StayEaseRepository] using Firebase Authentication,
 * Cloud Firestore real-time listeners, and Firebase Cloud Storage for listing photos.
 */
class FirebaseStayEaseRepository(
    private val auth: FirebaseAuth = Firebase.auth,
    private val firestore: FirebaseFirestore = Firebase.firestore,
    private val storage: FirebaseStorage = Firebase.storage,
) : StayEaseRepository, Closeable {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _listings = MutableStateFlow<List<Listing>>(emptyList())
    override val listings: StateFlow<List<Listing>> = _listings.asStateFlow()

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    override val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    private val _savedListingIds = MutableStateFlow<Set<String>>(emptySet())
    override val savedListingIds: StateFlow<Set<String>> = _savedListingIds.asStateFlow()

    private var listingsListener: ListenerRegistration? = null
    private var bookingsListener: ListenerRegistration? = null
    private var userProfileListener: ListenerRegistration? = null

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val firebaseUser = firebaseAuth.currentUser
        if (firebaseUser == null) {
            userProfileListener?.remove()
            userProfileListener = null
            bookingsListener?.remove()
            bookingsListener = null
            _currentUser.value = null
            _bookings.value = emptyList()
            _savedListingIds.value = emptySet()
        } else {
            attachUserProfileListener(firebaseUser)
        }
    }

    init {
        attachListingsListener()
        auth.addAuthStateListener(authStateListener)
    }

    // -------------------------------------------------------------------------
    // Real-time Firestore Listeners
    // -------------------------------------------------------------------------

    private fun attachListingsListener() {
        listingsListener?.remove()
        listingsListener = firestore.collection(FirebaseCollections.LISTINGS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Listings listener error", error)
                    return@addSnapshotListener
                }
                val parsed = snapshot?.documents
                    ?.mapNotNull { it.toListing() }
                    .orEmpty()
                _listings.value = parsed
            }
    }

    private fun attachUserProfileListener(firebaseUser: FirebaseUser) {
        userProfileListener?.remove()
        val userRef = firestore.collection(FirebaseCollections.USERS).document(firebaseUser.uid)
        userProfileListener = userRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "User profile listener error", error)
                return@addSnapshotListener
            }
            val parsedUser = snapshot?.toUser()
            if (parsedUser != null) {
                val roleChanged = _currentUser.value?.role != parsedUser.role ||
                    _currentUser.value?.id != parsedUser.id
                _currentUser.value = parsedUser
                _savedListingIds.value = snapshot.toSavedListingIds()
                if (roleChanged || bookingsListener == null) {
                    attachBookingsListener(parsedUser)
                }
            } else {
                // Create default user document if missing (e.g. first login from Console / OAuth)
                val fallbackUser = User(
                    id = firebaseUser.uid,
                    name = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                        ?: firebaseUser.email?.substringBefore("@")
                            ?.replaceFirstChar { it.uppercase() }
                        ?: "Traveller",
                    email = firebaseUser.email.orEmpty(),
                    role = UserRole.TRAVELLER,
                )
                _currentUser.value = fallbackUser
                attachBookingsListener(fallbackUser)
                scope.launch {
                    runCatching {
                        userRef.set(fallbackUser.toFirestoreMap(), SetOptions.merge()).await()
                    }
                }
            }
        }
    }

    private fun attachBookingsListener(user: User) {
        bookingsListener?.remove()
        val baseCollection = firestore.collection(FirebaseCollections.BOOKINGS)
        val query = if (user.role == UserRole.ADMIN) {
            baseCollection.orderBy(BookingFields.CREATED_AT, Query.Direction.DESCENDING)
        } else {
            baseCollection.whereEqualTo(BookingFields.USER_ID, user.id)
        }

        bookingsListener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Bookings listener error", error)
                return@addSnapshotListener
            }
            val parsed = snapshot?.documents
                ?.mapNotNull { it.toBooking() }
                ?.sortedByDescending { it.checkInDate }
                .orEmpty()
            _bookings.value = parsed
        }
    }

    // -------------------------------------------------------------------------
    // Authentication & User Profile
    // -------------------------------------------------------------------------

    override suspend fun signIn(email: String, password: String): Result<User> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter both email and password."))
        }
        return runCatching {
            val authResult = auth.signInWithEmailAndPassword(cleanEmail, password).await()
            val firebaseUser = authResult.user
                ?: throw IllegalStateException("Authentication failed. Please try again.")
            loadOrCreateUserProfile(firebaseUser)
        }
    }

    override suspend fun registerTraveller(
        name: String,
        email: String,
        password: String,
    ): Result<User> {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        if (cleanName.isBlank() || cleanEmail.isBlank() || password.length < 6) {
            return Result.failure(
                IllegalArgumentException("Enter your name, email, and a password of at least 6 characters.")
            )
        }
        return runCatching {
            val authResult = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val firebaseUser = authResult.user
                ?: throw IllegalStateException("Registration failed. Please try again.")

            firebaseUser.updateProfile(
                userProfileChangeRequest { displayName = cleanName }
            ).await()

            val newUser = User(
                id = firebaseUser.uid,
                name = cleanName,
                email = cleanEmail,
                role = UserRole.TRAVELLER,
                memberSince = LocalDate.now().year.toString(),
            )
            firestore.collection(FirebaseCollections.USERS)
                .document(firebaseUser.uid)
                .set(newUser.toFirestoreMap())
                .await()

            _currentUser.value = newUser
            newUser
        }
    }

    override suspend fun signInDemo(role: UserRole): User {
        val (email, password) = if (role == UserRole.ADMIN) {
            DEMO_ADMIN_EMAIL to DEMO_ADMIN_PASSWORD
        } else {
            DEMO_TRAVELLER_EMAIL to DEMO_TRAVELLER_PASSWORD
        }
        return signIn(email, password).getOrElse {
            throw IllegalStateException(
                "Demo Firebase account ($email) is not provisioned yet. Sign in with a Firebase Auth account."
            )
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        return runCatching {
            auth.sendPasswordResetEmail(cleanEmail).await()
        }.map { }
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
        return runCatching {
            val updated = current.copy(
                name = cleanName,
                phone = phone.trim(),
                city = city.trim().ifBlank { "Phnom Penh, Cambodia" },
                bio = bio.trim(),
            )
            firestore.collection(FirebaseCollections.USERS)
                .document(current.id)
                .set(updated.toFirestoreMap(_savedListingIds.value), SetOptions.merge())
                .await()

            auth.currentUser?.updateProfile(
                userProfileChangeRequest { displayName = cleanName }
            )?.await()

            _currentUser.value = updated
            updated
        }
    }

    override fun signOut() {
        auth.signOut()
    }

    // -------------------------------------------------------------------------
    // Listings, Search, Favorites & Reviews
    // -------------------------------------------------------------------------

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

    override suspend fun toggleSavedListing(listingId: String): Result<Unit> {
        val currentlySaved = listingId in _savedListingIds.value
        val updatedSet = if (currentlySaved) {
            _savedListingIds.value - listingId
        } else {
            _savedListingIds.value + listingId
        }
        _savedListingIds.value = updatedSet

        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        return runCatching {
            val updateValue = if (currentlySaved) {
                FieldValue.arrayRemove(listingId)
            } else {
                FieldValue.arrayUnion(listingId)
            }
            firestore.collection(FirebaseCollections.USERS)
                .document(uid)
                .set(mapOf(UserFields.SAVED_LISTING_IDS to updateValue), SetOptions.merge())
                .await()
            Unit
        }.onFailure {
            // Rollback optimistic update on failure
            _savedListingIds.update { if (currentlySaved) it + listingId else it - listingId }
        }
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
            dateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.US)),
            verifiedStay = _currentUser.value != null,
        )

        return runCatching {
            val listingRef = firestore.collection(FirebaseCollections.LISTINGS).document(listingId)
            firestore.runTransaction { tx ->
                val snap = tx.get(listingRef)
                val existing = snap.toListing()
                    ?: throw IllegalArgumentException("Listing not found.")
                val updatedReviews = listOf(review) + existing.reviews
                val avgRating = updatedReviews.map { it.rating }.average()
                tx.update(
                    listingRef,
                    mapOf(
                        ListingFields.REVIEWS to updatedReviews.map { it.toFirestoreMap() },
                        ListingFields.RATING to avgRating,
                        ListingFields.UPDATED_AT to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()
            review
        }
    }

    // -------------------------------------------------------------------------
    // Bookings
    // -------------------------------------------------------------------------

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
        if (!listing.isAvailable) {
            return Result.failure(IllegalStateException("This stay is currently paused."))
        }

        return runCatching {
            // Live server check for overlapping confirmed bookings on this listing
            val existingSnap = firestore.collection(FirebaseCollections.BOOKINGS)
                .whereEqualTo(BookingFields.LISTING_ID, listingId)
                .whereEqualTo(BookingFields.STATUS, BookingStatus.CONFIRMED.name)
                .get()
                .await()

            val hasOverlap = existingSnap.documents
                .mapNotNull { it.toBooking() }
                .any { datesOverlap(checkIn, checkOut, it.checkInDate, it.checkOutDate) }

            if (hasOverlap) {
                throw IllegalStateException(
                    "Sorry, those dates are unavailable or already booked. Please choose different dates."
                )
            }

            val nights = calculateNights(checkIn, checkOut)
            val totalUsd = nights * listing.pricePerNightUsd
            val docRef = firestore.collection(FirebaseCollections.BOOKINGS).document()
            val refCode = "SE-" + docRef.id.uppercase(Locale.US).take(6)

            val booking = Booking(
                id = docRef.id,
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
                createdAtLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US)),
            )

            docRef.set(booking.toFirestoreMap()).await()
            booking
        }
    }

    override suspend fun cancelBooking(bookingId: String): Result<Unit> {
        return runCatching {
            firestore.collection(FirebaseCollections.BOOKINGS)
                .document(bookingId)
                .update(BookingFields.STATUS, BookingStatus.CANCELLED.name)
                .await()
            Unit
        }
    }

    // -------------------------------------------------------------------------
    // Admin / Host Listing Management (+ Cloud Storage Photo Upload)
    // -------------------------------------------------------------------------

    override suspend fun saveListing(listing: Listing): Result<Listing> {
        if (listing.title.isBlank() || listing.city.isBlank()) {
            return Result.failure(IllegalArgumentException("Listing title and city are required."))
        }
        if (listing.pricePerNightUsd <= 0) {
            return Result.failure(IllegalArgumentException("Price per night must be greater than $0."))
        }

        return runCatching {
            val isNew = listing.id.isBlank()
            val docRef = if (isNew) {
                firestore.collection(FirebaseCollections.LISTINGS).document()
            } else {
                firestore.collection(FirebaseCollections.LISTINGS).document(listing.id)
            }

            // Upload any newly selected local content:// photos to Firebase Storage
            val resolvedPhotoUrls = uploadLocalPhotos(
                listingId = docRef.id,
                photoUris = listing.customPhotoUris,
            )

            val normalized = listing.copy(
                id = docRef.id,
                customPhotoUris = resolvedPhotoUrls,
            )

            docRef.set(
                normalized.toFirestoreMap(
                    uploadedPhotoUrls = resolvedPhotoUrls,
                    hostId = auth.currentUser?.uid,
                    isNew = isNew,
                ),
                SetOptions.merge(),
            ).await()

            normalized
        }
    }

    override suspend fun deleteListing(listingId: String): Result<Unit> {
        return runCatching {
            firestore.collection(FirebaseCollections.LISTINGS)
                .document(listingId)
                .delete()
                .await()
            Unit
        }
    }

    override suspend fun toggleListingAvailability(listingId: String, available: Boolean) {
        runCatching {
            firestore.collection(FirebaseCollections.LISTINGS)
                .document(listingId)
                .update(
                    mapOf(
                        ListingFields.IS_AVAILABLE to available,
                        ListingFields.UPDATED_AT to FieldValue.serverTimestamp(),
                    ),
                )
                .await()
        }.onFailure { error ->
            Log.w(TAG, "Failed to update listing availability", error)
        }
    }

    /**
     * Optional helper for initializing an empty Firestore `listings` collection
     * with StayEase's starter Cambodia stays.
     */
    suspend fun seedInitialListingsIfEmpty(): Result<Int> {
        return runCatching {
            val existing = firestore.collection(FirebaseCollections.LISTINGS)
                .limit(1)
                .get()
                .await()
            if (!existing.isEmpty) return@runCatching 0

            val batch = firestore.batch()
            val samples = MockStayEaseRepository.sampleListings()
            samples.forEach { sample ->
                val ref = firestore.collection(FirebaseCollections.LISTINGS).document(sample.id)
                batch.set(
                    ref,
                    sample.toFirestoreMap(
                        uploadedPhotoUrls = sample.customPhotoUris,
                        hostId = auth.currentUser?.uid,
                        isNew = true,
                    ),
                )
            }
            batch.commit().await()
            samples.size
        }
    }

    override fun close() {
        auth.removeAuthStateListener(authStateListener)
        listingsListener?.remove()
        bookingsListener?.remove()
        userProfileListener?.remove()
        scope.cancel()
    }

    private suspend fun loadOrCreateUserProfile(firebaseUser: FirebaseUser): User {
        val userRef = firestore.collection(FirebaseCollections.USERS).document(firebaseUser.uid)
        val snap = userRef.get().await()
        val existing = snap.toUser()
        if (existing != null) {
            _currentUser.value = existing
            _savedListingIds.value = snap.toSavedListingIds()
            return existing
        }
        val created = User(
            id = firebaseUser.uid,
            name = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                ?: firebaseUser.email?.substringBefore("@")
                    ?.replaceFirstChar { it.uppercase() }
                ?: "Traveller",
            email = firebaseUser.email.orEmpty(),
            role = UserRole.TRAVELLER,
            memberSince = LocalDate.now().year.toString(),
        )
        userRef.set(created.toFirestoreMap(), SetOptions.merge()).await()
        _currentUser.value = created
        return created
    }

    private suspend fun uploadLocalPhotos(
        listingId: String,
        photoUris: List<String>,
    ): List<String> {
        return photoUris.map { rawUri ->
            if (rawUri.startsWith("http://", ignoreCase = true) ||
                rawUri.startsWith("https://", ignoreCase = true)
            ) {
                rawUri
            } else {
                val fileName = "${UUID.randomUUID()}.jpg"
                val ref = storage.reference.child(StoragePaths.listingPhoto(listingId, fileName))
                ref.putFile(rawUri.toUri()).await()
                ref.downloadUrl.await().toString()
            }
        }
    }

    companion object {
        private const val TAG = "FirebaseStayEaseRepo"
        private const val DEMO_TRAVELLER_EMAIL = "traveller@stayease.kh"
        private const val DEMO_TRAVELLER_PASSWORD = "password123"
        private const val DEMO_ADMIN_EMAIL = "admin@stayease.kh"
        private const val DEMO_ADMIN_PASSWORD = "admin123"
    }
}
