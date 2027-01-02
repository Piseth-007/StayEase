package com.example.stayease.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.example.stayease.MainActivity
import com.example.stayease.R
import com.example.stayease.model.Booking
import com.example.stayease.preferences.AppCurrency
import com.example.stayease.preferences.StayEaseAppPreferences
import java.time.format.DateTimeFormatter
import java.util.Locale

object StayEaseNotificationHelper {
    private const val TAG = "StayEaseNotifications"

    const val CHANNEL_BOOKINGS = "stayease_bookings"
    const val CHANNEL_PUSH = "stayease_push"

    const val EXTRA_NAVIGATE_TO = "extra_navigate_to"
    const val DEST_BOOKINGS = "bookings"
    const val DEST_HOME = "home"

    private const val PREFS_NAME = "stayease_notification_prefs"
    private const val KEY_AUTO_PROMPTED = "has_auto_prompted_notifications"

    private val shortDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM", Locale.US)

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val bookingsChannel = NotificationChannel(
            CHANNEL_BOOKINGS,
            "Booking Updates",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Confirmations, cancellations, and stay status alerts."
            enableVibration(true)
        }

        val pushChannel = NotificationChannel(
            CHANNEL_PUSH,
            "StayEase Alerts & Offers",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Push notifications, seasonal room offers, and announcements."
            enableVibration(true)
        }

        manager.createNotificationChannel(bookingsChannel)
        manager.createNotificationChannel(pushChannel)
    }

    /**
     * Dynamically checks whether StayEase is currently allowed to post notifications.
     * Never caches grant state so runtime revocations in Android Settings are respected immediately.
     */
    fun hasNotificationPermission(context: Context): Boolean {
        val notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        return notificationsEnabled && (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
            )
    }

    fun hasAlreadyAutoPrompted(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_PROMPTED, false)
    }

    fun markAutoPrompted(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit {
                putBoolean(KEY_AUTO_PROMPTED, true)
            }
    }

    fun openNotificationSettings(context: Context) {
        val notificationIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val appDetailsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(notificationIntent)
        } catch (_: Exception) {
            try {
                context.startActivity(appDetailsIntent)
            } catch (e: Exception) {
                Log.w(TAG, "Unable to open notification settings", e)
            }
        }
    }

    fun showBookingConfirmedNotification(context: Context, booking: Booking): Boolean {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return false

        val nightsLabel = if (booking.totalNights == 1) "1 night" else "${booking.totalNights} nights"
        val dateSpan = "${booking.checkInDate.format(shortDateFormatter)} – ${booking.checkOutDate.format(shortDateFormatter)}"
        val roomLabel = booking.roomName.ifBlank { "Room" }
        val formattedTotal = AppCurrency.fromOption(StayEaseAppPreferences.preferredCurrency.value)
            .formatTotal(booking.totalPriceUsd)

        val shortBody = "${booking.listingTitle} · $nightsLabel · $formattedTotal"
        val expandedBody = buildString {
            append("Ref ${booking.referenceCode} · ${booking.listingTitle} ($roomLabel)\n")
            append("$dateSpan · $nightsLabel · $formattedTotal total.\n")
            append("Tap to open My Bookings.")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_BOOKINGS)
            .setSmallIcon(R.drawable.ic_notification_stayease)
            .setColor(ContextCompat.getColor(context, R.color.navy_primary))
            .setContentTitle("Booking Confirmed!")
            .setContentText(shortBody)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle("Booking Confirmed!")
                    .bigText(expandedBody)
                    .setSummaryText(booking.listingCity),
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(createDestinationPendingIntent(context, DEST_BOOKINGS, booking.id.hashCode()))
            .build()

        return postSafely(context, 1000 + (booking.id.hashCode() and 0x7FFF), notification)
    }

    fun showBookingCancelledNotification(context: Context, booking: Booking): Boolean {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return false

        val body = "${booking.listingTitle} (Ref ${booking.referenceCode}) has been cancelled. Tap to view My Bookings."
        val notification = NotificationCompat.Builder(context, CHANNEL_BOOKINGS)
            .setSmallIcon(R.drawable.ic_notification_stayease)
            .setColor(ContextCompat.getColor(context, R.color.navy_primary))
            .setContentTitle("Booking Cancelled")
            .setContentText("${booking.listingTitle} · Ref ${booking.referenceCode}")
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(createDestinationPendingIntent(context, DEST_BOOKINGS, booking.id.hashCode() + 17))
            .build()

        return postSafely(context, 2000 + (booking.id.hashCode() and 0x7FFF), notification)
    }

    fun showPushNotification(
        context: Context,
        title: String,
        body: String,
        destination: String = DEST_HOME,
    ): Boolean {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return false

        val requestCode = (System.currentTimeMillis() and 0x7FFFFFFF).toInt()
        val notification = NotificationCompat.Builder(context, CHANNEL_PUSH)
            .setSmallIcon(R.drawable.ic_notification_stayease)
            .setColor(ContextCompat.getColor(context, R.color.navy_primary))
            .setContentTitle(title.ifBlank { "StayEase" })
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createDestinationPendingIntent(context, destination, requestCode))
            .build()

        return postSafely(context, 3000 + (requestCode and 0x7FFF), notification)
    }

    private fun createDestinationPendingIntent(
        context: Context,
        destination: String,
        requestCode: Int,
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAVIGATE_TO, destination)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun postSafely(
        context: Context,
        notificationId: Int,
        notification: android.app.Notification,
    ): Boolean {
        return try {
            if (!hasNotificationPermission(context)) return false
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (e: SecurityException) {
            Log.w(TAG, "Notification permission revoked before posting notification", e)
            false
        }
    }
}
