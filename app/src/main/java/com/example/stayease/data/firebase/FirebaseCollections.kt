package com.example.stayease.data.firebase

/**
 * Single source of truth for Cloud Firestore collections, document fields,
 * and Firebase Storage paths used by StayEase.
 */
object FirebaseCollections {
    const val USERS = "users"
    const val LISTINGS = "listings"
    const val BOOKINGS = "bookings"
    const val BOOKED_SLOTS = "bookedSlots"

    object BookedSlotFields {
        const val ROOM_ID = "roomId"
        const val CHECK_IN_DATE = "checkInDate"
        const val CHECK_OUT_DATE = "checkOutDate"
        const val STATUS = "status"
    }

    object UserFields {
        const val NAME = "name"
        const val EMAIL = "email"
        const val ROLE = "role"
        const val PHONE = "phone"
        const val CITY = "city"
        const val MEMBER_SINCE = "memberSince"
        const val BIO = "bio"
        const val SAVED_LISTING_IDS = "savedListingIds"
        const val UPDATED_AT = "updatedAt"
    }

    object ListingFields {
        const val TITLE = "title"
        const val TYPE = "type"
        const val CITY = "city"
        const val ADDRESS = "address"
        const val LATITUDE = "latitude"
        const val LONGITUDE = "longitude"
        const val PRICE_PER_NIGHT_USD = "pricePerNightUsd"
        const val MAX_GUESTS = "maxGuests"
        const val RATING = "rating"
        const val DESCRIPTION = "description"
        const val AMENITIES = "amenities"
        const val CANCELLATION_POLICY = "cancellationPolicy"
        const val PHOTO_URLS = "photoUrls"
        const val PRESET_PHOTO_NAMES = "presetPhotoNames"
        const val IS_AVAILABLE = "isAvailable"
        const val HOST_NAME = "hostName"
        const val HOST_ID = "hostId"
        const val REVIEWS = "reviews"
        const val ROOMS = "rooms"
        const val IS_FEATURED = "isFeatured"
        const val IS_NEW = "isNew"
        const val DISCOUNT_PERCENT = "discountPercent"
        const val CREATED_AT = "createdAt"
        const val UPDATED_AT = "updatedAt"
    }

    object RoomFields {
        const val ID = "id"
        const val NAME = "name"
        const val BED_CONFIG = "bedConfig"
        const val MAX_GUESTS = "maxGuests"
        const val SIZE_SQM = "sizeSqm"
        const val PRICE_PER_NIGHT_USD = "pricePerNightUsd"
        const val AMENITIES = "amenities"
        const val PHOTO_URL = "photoUrl"
        const val PRESET_PHOTO_NAME = "presetPhotoName"
        const val IS_AVAILABLE = "isAvailable"
    }

    object ReviewFields {
        const val ID = "id"
        const val AUTHOR_NAME = "authorName"
        const val RATING = "rating"
        const val COMMENT = "comment"
        const val DATE_LABEL = "dateLabel"
        const val VERIFIED_STAY = "verifiedStay"
    }

    object BookingFields {
        const val REFERENCE_CODE = "referenceCode"
        const val LISTING_ID = "listingId"
        const val LISTING_TITLE = "listingTitle"
        const val LISTING_CITY = "listingCity"
        const val LISTING_PHOTO_URL = "listingPhotoUrl"
        const val LISTING_PRESET_PHOTO_NAME = "listingPresetPhotoName"
        const val LISTING_TYPE = "listingType"
        const val ROOM_ID = "roomId"
        const val ROOM_NAME = "roomName"
        const val USER_ID = "userId"
        const val GUEST_NAME = "guestName"
        const val GUEST_EMAIL = "guestEmail"
        const val GUEST_PHONE = "guestPhone"
        const val SPECIAL_REQUESTS = "specialRequests"
        const val CHECK_IN_DATE = "checkInDate"
        const val CHECK_OUT_DATE = "checkOutDate"
        const val GUESTS_COUNT = "guestsCount"
        const val PRICE_PER_NIGHT_USD = "pricePerNightUsd"
        const val TOTAL_NIGHTS = "totalNights"
        const val TOTAL_PRICE_USD = "totalPriceUsd"
        const val STATUS = "status"
        const val CREATED_AT_LABEL = "createdAtLabel"
        const val CREATED_AT = "createdAt"
    }
}
