package com.example.stayease.data.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import java.security.MessageDigest
import java.util.UUID

sealed interface GoogleTokenResult {
    data class Success(val idToken: String) : GoogleTokenResult
    data object Cancelled : GoogleTokenResult
    data class Error(val message: String) : GoogleTokenResult
}

/**
 * Uses Android Credential Manager + Google Identity Services to retrieve a Google ID token
 * for Firebase Authentication without legacy GoogleSignInClient APIs.
 */
object GoogleSignInHelper {

    suspend fun requestGoogleIdToken(context: Context): GoogleTokenResult {
        val activity = context.findActivity()
            ?: return GoogleTokenResult.Error("Unable to start Google Sign-In from this screen.")

        val webClientId = resolveDefaultWebClientId(context)
            ?: return GoogleTokenResult.Error(
                "Google Sign-In is not configured yet (missing default_web_client_id)."
            )

        val credentialManager = CredentialManager.create(activity)
        val hashedNonce = generateHashedNonce()

        val googleOption = GetSignInWithGoogleOption.Builder(webClientId)
            .setNonce(hashedNonce)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        return try {
            val response = credentialManager.getCredential(
                context = activity,
                request = request,
            )
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleTokenResult.Success(googleCredential.idToken)
            } else {
                GoogleTokenResult.Error("Unexpected credential type returned by Google.")
            }
        } catch (_: GetCredentialCancellationException) {
            GoogleTokenResult.Cancelled
        } catch (_: NoCredentialException) {
            GoogleTokenResult.Error(
                "No Google account is signed in on this device. Add a Google account in Settings or sign in with Email."
            )
        } catch (_: GoogleIdTokenParsingException) {
            GoogleTokenResult.Error("Could not read Google sign-in token. Please try again.")
        } catch (e: GetCredentialException) {
            GoogleTokenResult.Error(
                e.errorMessage?.toString()?.takeIf { it.isNotBlank() }
                    ?: "Google Sign-In failed. Please make sure Google Play Services is updated."
            )
        } catch (e: Exception) {
            GoogleTokenResult.Error(e.message ?: "Google Sign-In failed. Please try again.")
        }
    }

    private fun resolveDefaultWebClientId(context: Context): String? {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (resId == 0) return null
        return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    private fun generateHashedNonce(): String {
        val rawNonce = UUID.randomUUID().toString()
        val digest = MessageDigest.getInstance("SHA-256").digest(rawNonce.toByteArray())
        return digest.fold("") { acc, byte -> acc + "%02x".format(byte) }
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
