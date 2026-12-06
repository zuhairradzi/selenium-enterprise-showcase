package com.showcase.data.models.booker;

/** Response of POST /booking: the new id plus the booking as the server stored it. */
public record CreatedBooking(int bookingid, Booking booking) {}
