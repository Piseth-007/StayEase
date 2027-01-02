package com.example.stayease.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persistent on-device user preferences for StayEase (Currency, Language, Notification toggles).
 * Safe to use in Compose Previews and unit tests even if [initialize] has not been called.
 */
object StayEaseAppPreferences {
    const val CURRENCY_USD = "USD ($)"
    const val CURRENCY_KHR = "KHR (៛)"

    const val LANGUAGE_ENGLISH = "English"
    const val LANGUAGE_KHMER = "ភាសាខ្មែរ (Khmer)"

    private const val PREFS_NAME = "stayease_user_preferences"
    private const val KEY_CURRENCY = "preferred_currency"
    private const val KEY_LANGUAGE = "preferred_language"
    private const val KEY_BOOKING_NOTIFICATIONS = "booking_notifications_enabled"
    private const val KEY_DEAL_ALERTS = "deal_alerts_enabled"

    @Volatile
    private var prefs: SharedPreferences? = null

    private val _preferredCurrency = MutableStateFlow(CURRENCY_USD)
    val preferredCurrency: StateFlow<String> = _preferredCurrency.asStateFlow()

    private val _preferredLanguage = MutableStateFlow(LANGUAGE_ENGLISH)
    val preferredLanguage: StateFlow<String> = _preferredLanguage.asStateFlow()

    private val _bookingNotificationsEnabled = MutableStateFlow(true)
    val bookingNotificationsEnabled: StateFlow<Boolean> = _bookingNotificationsEnabled.asStateFlow()

    private val _dealAlertsEnabled = MutableStateFlow(true)
    val dealAlertsEnabled: StateFlow<Boolean> = _dealAlertsEnabled.asStateFlow()

    fun initialize(context: Context) {
        if (prefs != null) return
        synchronized(this) {
            if (prefs != null) return
            val sharedPrefs = context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs = sharedPrefs

            _preferredCurrency.value = sharedPrefs.getString(KEY_CURRENCY, CURRENCY_USD)
                ?.takeIf { it == CURRENCY_USD || it == CURRENCY_KHR }
                ?: CURRENCY_USD
            _preferredLanguage.value = sharedPrefs.getString(KEY_LANGUAGE, LANGUAGE_ENGLISH)
                ?.takeIf { it == LANGUAGE_ENGLISH || it == LANGUAGE_KHMER }
                ?: LANGUAGE_ENGLISH
            _bookingNotificationsEnabled.value =
                sharedPrefs.getBoolean(KEY_BOOKING_NOTIFICATIONS, true)
            _dealAlertsEnabled.value =
                sharedPrefs.getBoolean(KEY_DEAL_ALERTS, true)
        }
    }

    fun setPreferredCurrency(currency: String) {
        val normalized = if (currency == CURRENCY_KHR) CURRENCY_KHR else CURRENCY_USD
        _preferredCurrency.value = normalized
        prefs?.edit { putString(KEY_CURRENCY, normalized) }
    }

    fun setPreferredLanguage(language: String) {
        val normalized = if (language == LANGUAGE_KHMER) LANGUAGE_KHMER else LANGUAGE_ENGLISH
        _preferredLanguage.value = normalized
        prefs?.edit { putString(KEY_LANGUAGE, normalized) }
    }

    fun setBookingNotificationsEnabled(enabled: Boolean) {
        _bookingNotificationsEnabled.value = enabled
        prefs?.edit { putBoolean(KEY_BOOKING_NOTIFICATIONS, enabled) }
    }

    fun setDealAlertsEnabled(enabled: Boolean) {
        _dealAlertsEnabled.value = enabled
        prefs?.edit { putBoolean(KEY_DEAL_ALERTS, enabled) }
    }

    fun isDealAlertsEnabled(context: Context): Boolean {
        initialize(context)
        return _dealAlertsEnabled.value
    }
}
