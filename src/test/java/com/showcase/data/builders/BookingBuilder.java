package com.showcase.data.builders;

import com.showcase.data.models.booker.Booking;
import com.showcase.data.models.booker.BookingDates;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * WHY BUILDERS: aBooking().build() is "any valid booking"; a test changes only
 * the field it is about - aBooking().withTotalPrice(0) or aBooking().withoutFirstname().
 * Defaults are valid, unique and in the future, so tests never depend on each
 * other or on today's date.
 */
public final class BookingBuilder {

    private String firstname = "Api";
    private String lastname = "Guest-" + UUID.randomUUID().toString().substring(0, 8);
    private Integer totalprice = ThreadLocalRandom.current().nextInt(50, 500);
    private Boolean depositpaid = true;
    private LocalDate checkin = LocalDate.now().plusDays(30);
    private LocalDate checkout = checkin.plusDays(3);
    private String additionalneeds = "Breakfast";

    private BookingBuilder() {}

    public static BookingBuilder aBooking() {
        return new BookingBuilder();
    }

    public BookingBuilder withFirstname(String firstname) {
        this.firstname = firstname;
        return this;
    }

    public BookingBuilder withLastname(String lastname) {
        this.lastname = lastname;
        return this;
    }

    public BookingBuilder withTotalPrice(int totalprice) {
        this.totalprice = totalprice;
        return this;
    }

    public BookingBuilder withDepositPaid(boolean depositpaid) {
        this.depositpaid = depositpaid;
        return this;
    }

    public BookingBuilder withStay(LocalDate checkin, int nights) {
        this.checkin = checkin;
        this.checkout = checkin.plusDays(nights);
        return this;
    }

    public BookingBuilder withAdditionalNeeds(String additionalneeds) {
        this.additionalneeds = additionalneeds;
        return this;
    }

    /** For negative tests: the field is omitted from the JSON entirely. */
    public BookingBuilder withoutFirstname() {
        this.firstname = null;
        return this;
    }

    public BookingBuilder withoutBookingDates() {
        this.checkin = null;
        this.checkout = null;
        return this;
    }

    public Booking build() {
        BookingDates dates = (checkin == null && checkout == null) ? null : new BookingDates(checkin, checkout);
        return new Booking(firstname, lastname, totalprice, depositpaid, dates, additionalneeds);
    }
}
