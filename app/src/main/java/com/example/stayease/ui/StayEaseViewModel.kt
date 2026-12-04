package com.example.stayease.ui

import com.rupp.stayease.model.Booking
import com.rupp.stayease.model.Listing
import java.time.LocalDate

class StayEaseViewModel {
    @Suppress("UNUSED_PARAMETER")
    fun getListingById(listingId: String): Listing? {
        return null
    }
    
    @Suppress("UNUSED_PARAMETER")
    fun createInstantBooking(
        listingId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
        guestsCount: Int,
        onResult: (Result<Booking>) -> Unit
    ) {
    }
}
