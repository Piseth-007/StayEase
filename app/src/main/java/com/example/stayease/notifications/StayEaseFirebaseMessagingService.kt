package com.example.stayease.notifications

import android.util.Log
import com.example.stayease.preferences.StayEaseAppPreferences
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class StayEaseFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.i(TAG, "FCM registration token refreshed: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d(TAG, "FCM message received from: ${message.from}")

        if (!StayEaseAppPreferences.isDealAlertsEnabled(applicationContext)) {
            Log.d(TAG, "Suppressing push notification because Offers & New Rooms alerts are turned off.")
            return
        }

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "StayEase"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: message.data["message"]
            ?: "You have a new update in StayEase."
        val destination = message.data["destination"]
            ?: StayEaseNotificationHelper.DEST_HOME

        StayEaseNotificationHelper.showPushNotification(
            context = applicationContext,
            title = title,
            body = body,
            destination = destination,
        )
    }

    companion object {
        const val TAG = "StayEaseFCM"

        fun fetchAndLogRegistrationToken() {
            try {
                FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        Log.w(TAG, "Unable to fetch FCM registration token", task.exception)
                        return@addOnCompleteListener
                    }
                    val token = task.result
                    if (!token.isNullOrBlank()) {
                        Log.i(TAG, "FCM registration token: $token")
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "FirebaseMessaging unavailable on this device/build", e)
            }
        }
    }
}
