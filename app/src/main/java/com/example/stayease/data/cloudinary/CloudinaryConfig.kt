package com.example.stayease.data.cloudinary

/**
 * Free-tier Cloudinary configuration for uploading StayEase listing & room photos
 * without requiring Firebase Blaze / Cloud Storage.
 *
 * Setup steps (100% free, no credit card needed):
 * 1. Create a free account at https://cloudinary.com
 * 2. Copy your "Cloud Name" from the Dashboard and paste it into [CLOUD_NAME].
 * 3. Go to Settings -> Upload -> Upload presets -> Add upload preset:
 *    - Signing Mode: Unsigned
 *    - Preset Name: e.g. "stayease_unsigned"
 *    - Paste that name into [UPLOAD_PRESET].
 */
object CloudinaryConfig {
    const val CLOUD_NAME: String = "zorqbom5"
    const val UPLOAD_PRESET: String = "stayease_unsigned"
    const val BASE_FOLDER: String = "stayease/listings"

    val isConfigured: Boolean
        get() = CLOUD_NAME.isNotBlank() &&
            UPLOAD_PRESET.isNotBlank() &&
            CLOUD_NAME != "YOUR_CLOUD_NAME" &&
            UPLOAD_PRESET != "YOUR_UNSIGNED_UPLOAD_PRESET"

    fun listingFolder(listingId: String): String = "$BASE_FOLDER/$listingId"
}
