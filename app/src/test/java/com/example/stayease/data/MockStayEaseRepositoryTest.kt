package com.example.stayease.data

import com.example.stayease.model.BookingStatus
import com.example.stayease.model.SearchFilters
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MockStayEaseRepositoryTest {
    private val repository = MockStayEaseRepository()
    private val listing = repository.listings.value.first { it.isAvailable && it.availableRooms.isNotEmpty() }
    private val room = listing.availableRooms.first()
    // Far enough ahead to avoid the sample bookings.
    private val checkIn = LocalDate.now().plusYears(1)
    private val checkOut = checkIn.plusDays(3)

    private suspend fun book(from: LocalDate = checkIn, to: LocalDate = checkOut, guests: Int = 1) =
        repository.createInstantBooking(
            listingId = listing.id,
            checkIn = from,
            checkOut = to,
            guestsCount = guests,
            roomId = room.id,
            guestName = "Test Guest",
            guestEmail = "guest@example.com",
        )

    private fun isFree(from: LocalDate = checkIn, to: LocalDate = checkOut) =
        repository.isRoomAvailable(listing.id, room.id, from, to)

    @Test
    fun bookingBlocksOverlappingDatesOnly() = runTest {
        assertTrue(isFree())
        assertTrue(book().isSuccess)

        assertFalse(isFree())
        assertTrue(book(from = checkIn.plusDays(1)).isFailure)
        assertTrue("checkout day is free for the next guest", isFree(checkOut, checkOut.plusDays(1)))
    }

    @Test
    fun totalIsNightsTimesRoomPrice() = runTest {
        val booking = book().getOrThrow()
        assertEquals(3, booking.totalNights)
        assertEquals(3 * room.pricePerNightUsd, booking.totalPriceUsd)
    }

    @Test
    fun cancellingFreesTheRoom() = runTest {
        val booking = book().getOrThrow()
        assertTrue(repository.cancelBooking(booking.id).isSuccess)

        assertEquals(BookingStatus.CANCELLED, repository.bookings.value.first { it.id == booking.id }.status)
        assertTrue(isFree())
    }

    @Test
    fun rejectsTooManyGuestsAndInvalidDates() = runTest {
        assertTrue(book(guests = room.maxGuests + 1).isFailure)
        assertTrue(book(from = checkIn, to = checkIn).isFailure)
    }

    @Test
    fun searchOnlyReturnsListingsThatFitTheGroup() {
        val filters = SearchFilters(
            cityQuery = listing.city.uppercase(),
            checkInDate = checkIn,
            checkOutDate = checkOut,
            guests = 1,
            maxPriceUsd = 1000,
        )
        assertTrue(repository.searchAvailableListings(filters).any { it.id == listing.id })
        assertTrue(repository.searchAvailableListings(filters.copy(guests = 99)).isEmpty())
    }
}
