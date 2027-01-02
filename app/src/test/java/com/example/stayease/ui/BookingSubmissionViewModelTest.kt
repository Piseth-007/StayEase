package com.example.stayease.ui

import com.example.stayease.data.MockStayEaseRepository
import com.example.stayease.model.Booking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookingSubmissionViewModelTest {
    private val submission = BookingSubmissionViewModel()
    private val booking = MockStayEaseRepository.sampleBookings().first()

    @Test
    fun repeatedTapsCreateOneBooking() {
        var calls = 0
        var finish: (Result<Booking>) -> Unit = {}
        repeat(2) { submission.submit(onConfirmed = {}) { onResult -> calls++; finish = onResult } }
        assertTrue(submission.isSubmitting)

        finish(Result.success(booking))
        submission.submit(onConfirmed = {}) { calls++ }

        assertEquals(1, calls)
        assertEquals(booking, submission.confirmedBooking)
    }

    @Test
    fun failureShowsErrorAndAllowsRetry() {
        submission.submit(onConfirmed = {}) { it(Result.failure(IllegalStateException("Dates taken"))) }
        assertEquals("Dates taken", submission.errorMessage)
        assertNull(submission.confirmedBooking)
        assertFalse(submission.isSubmitting)

        submission.submit(onConfirmed = {}) { it(Result.success(booking)) }
        assertNull(submission.errorMessage)
        assertEquals(booking, submission.confirmedBooking)
    }
}
