package com.example.stayease.data

import android.content.Context
import android.util.Log
import com.example.stayease.data.firebase.FirebaseStayEaseRepository
import com.google.firebase.FirebaseApp

/**
 * Central repository provider for StayEase.
 *
 * Automatically activates [FirebaseStayEaseRepository] once `app/google-services.json`
 * is present and Firebase initializes; otherwise falls back to [MockStayEaseRepository]
 * so the app remains fully runnable offline and in Compose previews.
 */
object StayEaseRepositoryProvider {
    private const val TAG = "StayEaseRepoProvider"

    @Volatile
    private var activeRepository: StayEaseRepository = MockStayEaseRepository.shared

    @Volatile
    private var initialized: Boolean = false

    val repository: StayEaseRepository
        get() = activeRepository

    val isUsingFirebase: Boolean
        get() = activeRepository is FirebaseStayEaseRepository

    fun initialize(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val appContext = context.applicationContext
            val firebaseApp = FirebaseApp.getApps(appContext).firstOrNull()
                ?: runCatching { FirebaseApp.initializeApp(appContext) }.getOrNull()

            if (firebaseApp != null) {
                activeRepository = runCatching {
                    FirebaseStayEaseRepository(context = appContext)
                }.onSuccess {
                    Log.i(TAG, "Connected to live Firebase repository (${firebaseApp.options.projectId}).")
                }.onFailure { error ->
                    Log.w(TAG, "Firebase init failed, falling back to MockStayEaseRepository.", error)
                }.getOrDefault(MockStayEaseRepository.shared)
            } else {
                Log.i(TAG, "No google-services.json detected; using MockStayEaseRepository.")
                activeRepository = MockStayEaseRepository.shared
            }
            initialized = true
        }
    }
}
