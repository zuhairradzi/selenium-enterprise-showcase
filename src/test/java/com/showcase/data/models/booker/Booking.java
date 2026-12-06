package com.showcase.data.models.booker;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request AND response body of /booking. Field names match the API's JSON
 * exactly (it uses "firstname", not "firstName").
 *
 * NON_NULL: a field left null is left OUT of the JSON - that is how the
 * builder produces "missing field" requests for negative tests.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Booking(
        String firstname,
        String lastname,
        Integer totalprice,
        Boolean depositpaid,
        BookingDates bookingdates,
        String additionalneeds) {}
