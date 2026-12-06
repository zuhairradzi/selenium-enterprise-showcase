package com.showcase.api.booker;

import com.showcase.api.ApiSpecs;
import com.showcase.api.BaseApiClient;
import com.showcase.data.models.booker.Booking;
import io.qameta.allure.Step;
import io.restassured.response.Response;

/**
 * The /booking resource: create, read, update, delete.
 * Each method is one HTTP call and returns the raw Response - no assertions here.
 */
public class BookingClient extends BaseApiClient {

    private static final String BOOKING = "/booking";
    private static final String BOOKING_BY_ID = "/booking/{id}";
    private static final String TOKEN_COOKIE = "token";

    public BookingClient() {
        super(ApiSpecs.restfulBooker());
    }

    @Step("Create booking for {booking.firstname} {booking.lastname}")
    public Response create(Booking booking) {
        return request().body(booking).post(BOOKING);
    }

    @Step("Get booking {id}")
    public Response get(int id) {
        return request().pathParam("id", id).get(BOOKING_BY_ID);
    }

    @Step("Update booking {id}")
    public Response update(int id, Booking booking, String token) {
        return request()
                .pathParam("id", id)
                .cookie(TOKEN_COOKIE, token)
                .body(booking)
                .put(BOOKING_BY_ID);
    }

    @Step("Delete booking {id}")
    public Response delete(int id, String token) {
        return request().pathParam("id", id).cookie(TOKEN_COOKIE, token).delete(BOOKING_BY_ID);
    }
}
