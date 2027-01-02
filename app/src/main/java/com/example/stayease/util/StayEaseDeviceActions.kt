package com.example.stayease.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.stayease.model.Booking
import com.example.stayease.model.Listing
import com.example.stayease.preferences.AppCurrency
import com.example.stayease.preferences.StayEaseAppPreferences
import java.io.File
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object StayEaseDeviceActions {
    private const val TAG = "StayEaseDeviceActions"
    private const val RECEIPTS_DIR = "booking_receipts"

    private val shareDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US)

    /**
     * Shares a booking summary via an implicit ACTION_SEND text/plain intent with a chooser.
     */
    fun shareBooking(context: Context, booking: Booking) {
        val currency = AppCurrency.fromOption(StayEaseAppPreferences.preferredCurrency.value)
        val roomPart = booking.roomName.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
        val datePart = "${booking.checkInDate.format(shareDateFormatter)} – ${booking.checkOutDate.format(shareDateFormatter)}"
        val shareText = "${currency.formatTotal(booking.totalPriceUsd)}, ${booking.listingTitle}$roomPart, $datePart, Ref ${booking.referenceCode} (${booking.listingCity})"

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "StayEase Booking · ${booking.listingTitle}")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(sendIntent, "Share booking")
        context.startActivity(chooser)
    }

    /**
     * Shares a rental property summary via an implicit ACTION_SEND text/plain intent with a chooser.
     */
    fun shareListing(context: Context, listing: Listing) {
        val currency = AppCurrency.fromOption(StayEaseAppPreferences.preferredCurrency.value)
        val shareText = buildString {
            append("${listing.title} · ${listing.city}")
            append(" · ${currency.formatNightly(listing.pricePerNightUsd)}/night")
            if (listing.address.isNotBlank()) {
                append(" · ${listing.address}")
            }
            if (listing.description.isNotBlank()) {
                append("\n${listing.description.take(140)}")
            }
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, listing.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(sendIntent, "Share property")
        context.startActivity(chooser)
    }

    private fun receiptFileFor(context: Context, bookingId: String): File {
        val safeId = bookingId.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val dir = File(context.filesDir, RECEIPTS_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return File(dir, "$safeId.jpg")
    }

    /**
     * Returns the absolute path of a locally saved receipt photo for [bookingId], or null if none exists.
     * Saved only on-device inside filesDir — persists across restarts and Firestore reloads.
     */
    fun getLocalReceiptPhotoPath(context: Context, bookingId: String): String? {
        val file = receiptFileFor(context, bookingId)
        return if (file.exists() && file.length() > 0L) file.absolutePath else null
    }

    /**
     * Copies the picked photo URI into app-private filesDir under [bookingId] (no storage permission required).
     */
    suspend fun saveLocalReceiptPhoto(
        context: Context,
        bookingId: String,
        sourceUri: Uri,
    ): String? = withContext(Dispatchers.IO) {
        try {
            val targetFile = receiptFileFor(context, bookingId)
            val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            if (tempFile.length() == 0L) {
                tempFile.delete()
                return@withContext null
            }
            if (targetFile.exists()) {
                targetFile.delete()
            }
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            targetFile.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save local receipt photo for booking $bookingId", e)
            null
        }
    }

    fun deleteLocalReceiptPhoto(context: Context, bookingId: String): Boolean {
        val file = receiptFileFor(context, bookingId)
        return file.exists() && file.delete()
    }
}
