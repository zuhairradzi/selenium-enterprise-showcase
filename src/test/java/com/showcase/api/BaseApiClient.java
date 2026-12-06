package com.showcase.api;

import static io.restassured.RestAssured.given;

import io.restassured.specification.RequestSpecification;

/**
 * WHY THIS EXISTS: the API twin of BasePage. Clients describe WHAT the API offers
 * (create a booking, get a token); the spec decides HOW requests are sent.
 *
 * RULE: like page objects, clients never assert. They return the Response and
 * the test decides whether 200, 403 or 404 is the right answer.
 *
 * Clients hold no per-test state, so one instance is safe across parallel tests.
 */
public abstract class BaseApiClient {

    private final RequestSpecification spec;

    protected BaseApiClient(RequestSpecification spec) {
        this.spec = spec;
    }

    /** A fresh request built on the shared spec - never mutate the shared spec itself. */
    protected RequestSpecification request() {
        return given().spec(spec);
    }
}
