package com.example.stayease.data.firebase

import com.example.stayease.R
import com.example.stayease.data.firebase.FirebaseCollections.BookingFields
import com.example.stayease.data.firebase.FirebaseCollections.ListingFields
import com.example.stayease.data.firebase.FirebaseCollections.ReviewFields
import com.example.stayease.data.firebase.FirebaseCollections.RoomFields
import com.example.stayease.data.firebase.FirebaseCollections.UserFields
import com.example.stayease.model.Booking
import com.example.stayease.model.BookingStatus
import com.example.stayease.model.Listing
import com.example.stayease.model.Review
import com.example.stayease.model.RoomOption
import com.example.stayease.model.StayType
import com.example.stayease.model.User
import com.example.stayease.model.UserRole
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import java.time.LocalDate

/**
 * Bidirectional mappers between StayEase domain models and Cloud Firestore documents.
 * Uses explicit field maps so models remain R8-safe and decouple LocalDate / enums / drawable IDs.
 */
object FirebaseMappers {

    private val presetDrawableByName: Map<String, Int> = mapOf(
        "stay_rooftop_pool" to R.drawable.stay_rooftop_pool,
        "stay_lobby_reception" to R.drawable.stay_lobby_reception,
        "stay_room_balcony" to R.drawable.stay_room_balcony,
        "stay_room_city_view" to R.drawable.stay_room_city_view,
        "stay_room_wood_headboard" to R.drawable.stay_room_wood_headboard,
        "stay_suite_romantic" to R.drawable.stay_suite_romantic,
        "stay_pool_loungers" to R.drawable.stay_pool_loungers,
        "stay_restaurant" to R.drawable.stay_restaurant,
        "stay_room_art" to R.drawable.stay_room_art,
        "stay_national_museum" to R.drawable.stay_national_museum,
    )

    private val presetNameByDrawable: Map<Int, String> =
        presetDrawableByName.entries.associate { (name, resId) -> resId to name }

    fun presetNameForResId(resId: Int): String? = presetNameByDrawable[resId]

    fun resIdForPresetName(name: String?): Int? = name?.let { presetDrawableByName[it] }

    // -------------------------------------------------------------------------
    // User
    // -------------------------------------------------------------------------

    fun User.toFirestoreMap(savedListingIds: Set<String> = emptySet()): Map<String, Any> = mapOf(
        UserFields.NAME to name,
        UserFields.EMAIL to email,
        UserFields.ROLE to role.name,
        UserFields.PHONE to phone,
        UserFields.CITY to city,
        UserFields.MEMBER_SINCE to memberSince,
        UserFields.BIO to bio,
        UserFields.SAVED_LISTING_IDS to savedListingIds.toList(),
        UserFields.UPDATED_AT to FieldValue.serverTimestamp(),
    )

    fun DocumentSnapshot.toUser(): User? {
        if (!exists()) return null
        val role = runCatching {
            UserRole.valueOf(getString(UserFields.ROLE).orEmpty())
        }.getOrDefault(UserRole.TRAVELLER)

        return User(
            id = id,
            name = getString(UserFields.NAME).orEmpty().ifBlank { "Traveller" },
            email = getString(UserFields.EMAIL).orEmpty(),
            role = role,
            phone = getString(UserFields.PHONE).orEmpty(),
            city = getString(UserFields.CITY).orEmpty().ifBlank { "Phnom Penh, Cambodia" },
            memberSince = getString(UserFields.MEMBER_SINCE).orEmpty().ifBlank {
                LocalDate.now().year.toString()
            },
            bio = getString(UserFields.BIO).orEmpty(),
        )
    }

    fun DocumentSnapshot.toSavedListingIds(): Set<String> {
        val raw = get(UserFields.SAVED_LISTING_IDS) as? List<*> ?: return emptySet()
        return raw.mapNotNull { it as? String }.toSet()
    }

    // -------------------------------------------------------------------------
    // Listing & Reviews
    // -------------------------------------------------------------------------

    fun Review.toFirestoreMap(): Map<String, Any> = mapOf(
        ReviewFields.ID to id,
        ReviewFields.AUTHOR_NAME to authorName,
        ReviewFields.RATING to rating,
        ReviewFields.COMMENT to comment,
        ReviewFields.DATE_LABEL to dateLabel,
        ReviewFields.VERIFIED_STAY to verifiedStay,
    )

    fun mapToReview(raw: Map<*, *>): Review? {
        val id = raw[ReviewFields.ID] as? String ?: return null
        val comment = raw[ReviewFields.COMMENT] as? String ?: return null
        val rating = (raw[ReviewFields.RATING] as? Number)?.toDouble() ?: 5.0
        return Review(
            id = id,
            authorName = (raw[ReviewFields.AUTHOR_NAME] as? String).orEmpty().ifBlank { "Guest" },
            rating = rating,
            comment = comment,
            dateLabel = (raw[ReviewFields.DATE_LABEL] as? String).orEmpty(),
            verifiedStay = raw[ReviewFields.VERIFIED_STAY] as? Boolean ?: true,
        )
    }

    fun RoomOption.toFirestoreMap(): Map<String, Any> = buildMap {
        put(RoomFields.ID, id)
        put(RoomFields.NAME, name)
        put(RoomFields.BED_CONFIG, bedConfig)
        put(RoomFields.MAX_GUESTS, maxGuests)
        put(RoomFields.SIZE_SQM, sizeSqm)
        put(RoomFields.PRICE_PER_NIGHT_USD, pricePerNightUsd)
        put(RoomFields.AMENITIES, amenities)
        photoUri?.takeIf { it.isNotBlank() }?.let { put(RoomFields.PHOTO_URL, it) }
        presetNameForResId(photoResId)?.let { put(RoomFields.PRESET_PHOTO_NAME, it) }
        put(RoomFields.IS_AVAILABLE, isAvailable)
    }

    fun mapToRoomOption(raw: Map<*, *>): RoomOption? {
        val id = raw[RoomFields.ID] as? String ?: return null
        val name = raw[RoomFields.NAME] as? String ?: return null
        return RoomOption(
            id = id,
            name = name,
            bedConfig = (raw[RoomFields.BED_CONFIG] as? String).orEmpty().ifBlank { "1 Queen Bed" },
            maxGuests = (raw[RoomFields.MAX_GUESTS] as? Number)?.toInt() ?: 2,
            sizeSqm = (raw[RoomFields.SIZE_SQM] as? Number)?.toInt() ?: 28,
            pricePerNightUsd = (raw[RoomFields.PRICE_PER_NIGHT_USD] as? Number)?.toInt() ?: 45,
            amenities = (raw[RoomFields.AMENITIES] as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            photoResId = resIdForPresetName(raw[RoomFields.PRESET_PHOTO_NAME] as? String) ?: 0,
            photoUri = raw[RoomFields.PHOTO_URL] as? String,
            isAvailable = raw[RoomFields.IS_AVAILABLE] as? Boolean ?: true,
        )
    }

    fun Listing.toFirestoreMap(
        uploadedPhotoUrls: List<String>,
        hostId: String? = null,
        isNew: Boolean = false,
    ): Map<String, Any> {
        val presetNames = photoUrls.mapNotNull(::presetNameForResId)
        return buildMap {
            put(ListingFields.TITLE, title)
            put(ListingFields.TYPE, type.name)
            put(ListingFields.CITY, city)
            put(ListingFields.ADDRESS, address)
            put(ListingFields.LATITUDE, latitude)
            put(ListingFields.LONGITUDE, longitude)
            put(ListingFields.PRICE_PER_NIGHT_USD, pricePerNightUsd)
            put(ListingFields.MAX_GUESTS, maxGuests)
            put(ListingFields.RATING, rating)
            put(ListingFields.DESCRIPTION, description)
            put(ListingFields.AMENITIES, amenities)
            put(ListingFields.CANCELLATION_POLICY, cancellationPolicy)
            put(ListingFields.PHOTO_URLS, uploadedPhotoUrls)
            put(ListingFields.PRESET_PHOTO_NAMES, presetNames)
            put(ListingFields.IS_AVAILABLE, isAvailable)
            put(ListingFields.HOST_NAME, hostName)
            if (!hostId.isNullOrBlank()) {
                put(ListingFields.HOST_ID, hostId)
            }
            put(ListingFields.REVIEWS, reviews.map { it.toFirestoreMap() })
            put(ListingFields.ROOMS, rooms.map { it.toFirestoreMap() })
            put(ListingFields.IS_FEATURED, isFeatured)
            put(ListingFields.IS_NEW, this@toFirestoreMap.isNew)
            put(ListingFields.DISCOUNT_PERCENT, discountPercent)
            put(ListingFields.UPDATED_AT, FieldValue.serverTimestamp())
            if (isNew) {
                put(ListingFields.CREATED_AT, FieldValue.serverTimestamp())
            }
        }
    }

    fun DocumentSnapshot.toListing(): Listing? {
        if (!exists()) return null
        val title = getString(ListingFields.TITLE) ?: return null
        val type = runCatching {
            StayType.valueOf(getString(ListingFields.TYPE).orEmpty())
        }.getOrDefault(StayType.HOTEL)

        val amenities = (get(ListingFields.AMENITIES) as? List<*>)
            ?.mapNotNull { it as? String }
            .orEmpty()

        val remotePhotoUrls = (get(ListingFields.PHOTO_URLS) as? List<*>)
            ?.mapNotNull { it as? String }
            .orEmpty()

        val presetResIds = (get(ListingFields.PRESET_PHOTO_NAMES) as? List<*>)
            ?.mapNotNull { resIdForPresetName(it as? String) }
            .orEmpty()

        val reviews = (get(ListingFields.REVIEWS) as? List<*>)
            ?.mapNotNull { item -> (item as? Map<*, *>)?.let(::mapToReview) }
            .orEmpty()

        val rooms = (get(ListingFields.ROOMS) as? List<*>)
            ?.mapNotNull { item -> (item as? Map<*, *>)?.let(::mapToRoomOption) }
            .orEmpty()

        return Listing(
            id = id,
            title = title,
            type = type,
            city = getString(ListingFields.CITY).orEmpty(),
            address = getString(ListingFields.ADDRESS).orEmpty(),
            latitude = getDouble(ListingFields.LATITUDE) ?: 11.5564,
            longitude = getDouble(ListingFields.LONGITUDE) ?: 104.9282,
            pricePerNightUsd = (getLong(ListingFields.PRICE_PER_NIGHT_USD) ?: 45L).toInt(),
            maxGuests = (getLong(ListingFields.MAX_GUESTS) ?: 2L).toInt(),
            rating = getDouble(ListingFields.RATING) ?: 4.8,
            description = getString(ListingFields.DESCRIPTION).orEmpty(),
            amenities = amenities,
            cancellationPolicy = getString(ListingFields.CANCELLATION_POLICY).orEmpty(),
            photoUrls = presetResIds,
            customPhotoUris = remotePhotoUrls,
            isAvailable = getBoolean(ListingFields.IS_AVAILABLE) ?: true,
            hostName = getString(ListingFields.HOST_NAME).orEmpty().ifBlank { "StayEase Host" },
            reviews = reviews,
            isFeatured = getBoolean(ListingFields.IS_FEATURED) ?: false,
            isNew = getBoolean(ListingFields.IS_NEW) ?: false,
            discountPercent = (getLong(ListingFields.DISCOUNT_PERCENT) ?: 0L).toInt(),
            rooms = rooms,
        )
    }

    // -------------------------------------------------------------------------
    // Booking
    // -------------------------------------------------------------------------

    fun Booking.toFirestoreMap(): Map<String, Any> = buildMap {
        put(BookingFields.REFERENCE_CODE, referenceCode)
        put(BookingFields.LISTING_ID, listingId)
        put(BookingFields.LISTING_TITLE, listingTitle)
        put(BookingFields.LISTING_CITY, listingCity)
        listingPhotoUri?.takeIf { it.isNotBlank() }?.let {
            put(BookingFields.LISTING_PHOTO_URL, it)
        }
        presetNameForResId(listingPhotoUrl)?.let {
            put(BookingFields.LISTING_PRESET_PHOTO_NAME, it)
        }
        put(BookingFields.LISTING_TYPE, listingType.name)
        put(BookingFields.ROOM_ID, roomId)
        put(BookingFields.ROOM_NAME, roomName)
        put(BookingFields.USER_ID, userId)
        put(BookingFields.GUEST_NAME, guestName)
        put(BookingFields.GUEST_EMAIL, guestEmail)
        put(BookingFields.GUEST_PHONE, guestPhone)
        put(BookingFields.SPECIAL_REQUESTS, specialRequests)
        put(BookingFields.CHECK_IN_DATE, checkInDate.toString())
        put(BookingFields.CHECK_OUT_DATE, checkOutDate.toString())
        put(BookingFields.GUESTS_COUNT, guestsCount)
        put(BookingFields.PRICE_PER_NIGHT_USD, pricePerNightUsd)
        put(BookingFields.TOTAL_NIGHTS, totalNights)
        put(BookingFields.TOTAL_PRICE_USD, totalPriceUsd)
        put(BookingFields.STATUS, status.name)
        put(BookingFields.CREATED_AT_LABEL, createdAtLabel)
        put(BookingFields.CREATED_AT, FieldValue.serverTimestamp())
    }

    fun DocumentSnapshot.toBooking(): Booking? {
        if (!exists()) return null
        val listingId = getString(BookingFields.LISTING_ID) ?: return null
        val checkIn = runCatching {
            LocalDate.parse(getString(BookingFields.CHECK_IN_DATE).orEmpty())
        }.getOrNull() ?: return null
        val checkOut = runCatching {
            LocalDate.parse(getString(BookingFields.CHECK_OUT_DATE).orEmpty())
        }.getOrNull() ?: return null

        val type = runCatching {
            StayType.valueOf(getString(BookingFields.LISTING_TYPE).orEmpty())
        }.getOrDefault(StayType.HOTEL)

        val status = runCatching {
            BookingStatus.valueOf(getString(BookingFields.STATUS).orEmpty())
        }.getOrDefault(BookingStatus.CONFIRMED)

        return Booking(
            id = id,
            referenceCode = getString(BookingFields.REFERENCE_CODE).orEmpty(),
            listingId = listingId,
            listingTitle = getString(BookingFields.LISTING_TITLE).orEmpty(),
            listingCity = getString(BookingFields.LISTING_CITY).orEmpty(),
            listingPhotoUrl = resIdForPresetName(getString(BookingFields.LISTING_PRESET_PHOTO_NAME)) ?: 0,
            listingPhotoUri = getString(BookingFields.LISTING_PHOTO_URL),
            listingType = type,
            roomId = getString(BookingFields.ROOM_ID).orEmpty(),
            roomName = getString(BookingFields.ROOM_NAME).orEmpty(),
            userId = getString(BookingFields.USER_ID).orEmpty(),
            guestName = getString(BookingFields.GUEST_NAME).orEmpty(),
            guestEmail = getString(BookingFields.GUEST_EMAIL).orEmpty(),
            guestPhone = getString(BookingFields.GUEST_PHONE).orEmpty(),
            specialRequests = getString(BookingFields.SPECIAL_REQUESTS).orEmpty(),
            checkInDate = checkIn,
            checkOutDate = checkOut,
            guestsCount = (getLong(BookingFields.GUESTS_COUNT) ?: 1L).toInt(),
            pricePerNightUsd = (getLong(BookingFields.PRICE_PER_NIGHT_USD) ?: 0L).toInt(),
            totalNights = (getLong(BookingFields.TOTAL_NIGHTS) ?: 1L).toInt(),
            totalPriceUsd = (getLong(BookingFields.TOTAL_PRICE_USD) ?: 0L).toInt(),
            status = status,
            createdAtLabel = getString(BookingFields.CREATED_AT_LABEL).orEmpty(),
        )
    }
}
