package com.example.stayease.ui.screens

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class GuestDetailsValidationTest {
    private val valid = GuestBookingDetails(
        fullName = "Sokha Chan",
        email = "sokha@example.com",
        phone = "+855 12 345 678",
        nationality = "Cambodia",
        arrivalWindow = "14:00 – 16:00",
        specialRequests = "",
    )

    @Test
    fun acceptsValidDetailsUpToTheLimits() {
        assertNull(guestDetailsError(valid))
        assertNull(
            guestDetailsError(
                valid.copy(
                    fullName = "a".repeat(100),
                    phone = "1".repeat(30),
                    nationality = "a".repeat(60),
                    specialRequests = "a".repeat(900),
                )
            )
        )
    }

    @Test
    fun rejectsDetailsTheDatabaseWouldRefuse() {
        listOf(
            valid.copy(fullName = ""),
            valid.copy(fullName = "a".repeat(101)),
            valid.copy(email = "a@b."),
            valid.copy(email = "a b@example.com"),
            valid.copy(phone = "123"),
            valid.copy(phone = "1".repeat(31)),
            valid.copy(nationality = "a".repeat(61)),
            valid.copy(specialRequests = "a".repeat(901)),
        ).forEach { assertNotNull(it.toString(), guestDetailsError(it)) }
    }
}
