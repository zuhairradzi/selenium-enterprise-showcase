package com.showcase.tests.api;

import static com.showcase.data.builders.BookingBuilder.aBooking;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

import com.showcase.data.models.booker.CreatedBooking;
import com.showcase.reporting.Epics;
import com.showcase.tests.BaseApiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

/**
 * WHY CONTRACT TESTS: functional tests check VALUES ("lastname is Smith").
 * A contract test checks the SHAPE - field names, types, required fields - so a
 * renamed or retyped field is caught even when no functional test reads it.
 * The contract lives in src/test/resources/schemas/booking.schema.json.
 */
@Epic(Epics.BOOKING_API)
@Feature("API contract")
public class BookingContractTest extends BaseApiTest {

    @Story("Booking schema")
    @Severity(SeverityLevel.CRITICAL)
    @Test(
            groups = {"api", "regression"},
            description = "GET /booking/{id} matches the booking JSON schema")
    public void getBookingMatchesContract() {
        CreatedBooking existing = givenAnExistingBooking(aBooking().build());

        bookings.get(existing.bookingid())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking.schema.json"));
    }

    @Story("Booking schema")
    @Severity(SeverityLevel.NORMAL)
    @Test(
            groups = {"api", "regression"},
            description = "Optional field may be absent and still match the contract")
    public void bookingWithoutOptionalFieldMatchesContract() {
        CreatedBooking existing =
                givenAnExistingBooking(aBooking().withAdditionalNeeds(null).build());

        bookings.get(existing.bookingid())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking.schema.json"));
    }
}
