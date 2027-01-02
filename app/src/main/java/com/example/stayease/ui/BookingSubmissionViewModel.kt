package com.example.stayease.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.stayease.model.Booking

/**
 * State of one booking attempt. Scoped to the review screen's navigation entry, so it survives
 * rotation but starts fresh for the next booking.
 */
class BookingSubmissionViewModel : ViewModel() {
    var isSubmitting by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** Only set once the repository has accepted the booking. */
    var confirmedBooking by mutableStateOf<Booking?>(null)
        private set

    fun submit(
        onConfirmed: (Booking) -> Unit,
        createBooking: (onResult: (Result<Booking>) -> Unit) -> Unit,
    ) {
        if (isSubmitting || confirmedBooking != null) return
        isSubmitting = true
        errorMessage = null
        createBooking { result ->
            isSubmitting = false
            result
                .onSuccess { booking ->
                    confirmedBooking = booking
                    onConfirmed(booking)
                }
                .onFailure { error ->
                    errorMessage = error.message ?: "Could not complete your booking. Please try again."
                }
        }
    }
}
