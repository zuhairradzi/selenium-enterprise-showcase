package com.showcase.steps.api;

import static com.showcase.data.builders.BookingBuilder.aBooking;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.api.booker.AuthClient;
import com.showcase.api.booker.BookingClient;
import com.showcase.data.TestUsers;
import com.showcase.data.builders.BookingBuilder;
import com.showcase.data.models.booker.Booking;
import com.showcase.data.models.booker.CreatedBooking;
import com.showcase.steps.context.ApiContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.UUID;

/**
 * Thin API steps on top of the SAME AuthClient/BookingClient the TestNG API tests
 * use. PicoContainer injects the clients and the per-scenario ApiContext.
 */
public class BookingApiSteps {

    private final ApiContext api;
    private final AuthClient auth;
    private final BookingClient bookings;

    public BookingApiSteps(ApiContext api, AuthClient auth, BookingClient bookings) {
        this.api = api;
        this.auth = auth;
        this.bookings = bookings;
    }

    @Given("the admin has a valid API token")
    public void theAdminHasAValidApiToken() {
        api.token(auth.tokenFor(TestUsers.bookerAdmin()));
    }

    @Given("a valid booking request")
    public void aValidBookingRequest() {
        api.bookingRequest(aBooking().build());
    }

    @Given("a valid booking request without {}")
    public void aValidBookingRequestWithout(String field) {
        BookingBuilder builder = switch (field) {
            case "firstname" -> aBooking().withoutFirstname();
            case "booking dates" -> aBooking().withoutBookingDates();
            default -> throw new IllegalArgumentException("No builder option for missing '" + field + "'");
        };
        api.bookingRequest(builder.build());
    }

    @Given("an existing booking")
    public void anExistingBooking() {
        aValidBookingRequest();
        theBookingIsCreated();
        theResponseStatusIs(200);
    }

    @When("the booking is created")
    public void theBookingIsCreated() {
        api.lastResponse(bookings.create(api.bookingRequest()));
        if (api.lastResponse().statusCode() == 200) {
            api.bookingId(api.lastResponse().as(CreatedBooking.class).bookingid());
        }
    }

    @When("the booking is deleted with the admin token")
    public void theBookingIsDeletedWithTheAdminToken() {
        api.lastResponse(bookings.delete(api.bookingId(), api.token()));
    }

    @When("the booking is {word} with an invalid token")
    public void theBookingIsChangedWithAnInvalidToken(String action) {
        String invalidToken = "invalid-" + UUID.randomUUID();
        api.lastResponse(
                switch (action) {
                    case "updated" ->
                        bookings.update(api.bookingId(), aBooking().build(), invalidToken);
                    case "deleted" -> bookings.delete(api.bookingId(), invalidToken);
                    default -> throw new IllegalArgumentException("Use updated or deleted - not '" + action + "'");
                });
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int expectedStatus) {
        assertThat(api.lastResponse().statusCode()).isEqualTo(expectedStatus);
    }

    @Then("the booking can be read back unchanged")
    public void theBookingCanBeReadBackUnchanged() {
        assertThat(bookings.get(api.bookingId()).as(Booking.class)).isEqualTo(api.bookingRequest());
    }

    @Then("the booking still exists unchanged")
    public void theBookingStillExistsUnchanged() {
        theBookingCanBeReadBackUnchanged();
    }

    @Then("the booking no longer exists")
    public void theBookingNoLongerExists() {
        assertThat(bookings.get(api.bookingId()).statusCode()).isEqualTo(404);
    }

    @Then("the booking matches the booking contract")
    public void theBookingMatchesTheBookingContract() {
        bookings.get(api.bookingId()).then().body(matchesJsonSchemaInClasspath("schemas/booking.schema.json"));
    }
}
