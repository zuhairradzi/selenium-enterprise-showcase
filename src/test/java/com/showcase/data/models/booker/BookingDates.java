package com.showcase.data.models.booker;

import java.time.LocalDate;

/** Real dates, not strings: the builder can say "30 days from today" and Jackson writes "2027-01-31". */
public record BookingDates(LocalDate checkin, LocalDate checkout) {}
