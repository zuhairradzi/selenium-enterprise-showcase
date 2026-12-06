package com.showcase.steps.context;

import com.showcase.data.models.booker.Booking;
import io.restassured.response.Response;
import java.util.ArrayList;
import java.util.List;

/**
 * Per-scenario state for API steps: what we sent, what came back, and which
 * bookings to delete afterwards. Created fresh by PicoContainer for every
 * scenario, so parallel scenarios never share it.
 */
public class ApiContext {

    private String token;
    private Booking bookingRequest;
    private Integer bookingId;
    private Response lastResponse;
    private final List<Integer> bookingsToDelete = new ArrayList<>();

    public String token() {
        return require(token, "token");
    }

    public void token(String token) {
        this.token = token;
    }

    public Booking bookingRequest() {
        return require(bookingRequest, "booking request");
    }

    public void bookingRequest(Booking bookingRequest) {
        this.bookingRequest = bookingRequest;
    }

    public int bookingId() {
        return require(bookingId, "booking id");
    }

    /** Remembering the id also schedules the booking for clean-up. */
    public void bookingId(int bookingId) {
        this.bookingId = bookingId;
        bookingsToDelete.add(bookingId);
    }

    public Response lastResponse() {
        return require(lastResponse, "response");
    }

    public void lastResponse(Response lastResponse) {
        this.lastResponse = lastResponse;
    }

    public List<Integer> bookingsToDelete() {
        return List.copyOf(bookingsToDelete);
    }

    private static <T> T require(T value, String what) {
        if (value == null) {
            throw new IllegalStateException("No " + what + " yet - an earlier step should have set it");
        }
        return value;
    }
}
