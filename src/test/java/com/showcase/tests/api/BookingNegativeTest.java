package com.showcase.tests.api;

import static com.showcase.data.builders.BookingBuilder.aBooking;
import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.data.TestUsers;
import com.showcase.data.models.booker.Booking;
import com.showcase.data.models.booker.CreatedBooking;
import com.showcase.data.models.booker.TokenResponse;
import com.showcase.reporting.Epics;
import com.showcase.tests.BaseApiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import java.util.UUID;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Negative cases: the API must refuse what it should refuse.
 * Where restful-booker answers with an unusual status, the test pins the ACTUAL
 * behaviour and the comment says what a well-designed API would return.
 */
@Epic(Epics.BOOKING_API)
@Feature("Booking API")
public class BookingNegativeTest extends BaseApiTest {

    private static String invalidToken() {
        return "invalid-" + UUID.randomUUID();
    }

    @Story("Authorisation")
    @Severity(SeverityLevel.CRITICAL)
    @Test(
            groups = {"api", "regression"},
            description = "Updating with an invalid token is forbidden")
    public void updateWithInvalidTokenIsForbidden() {
        CreatedBooking existing = givenAnExistingBooking(aBooking().build());
        Booking attemptedChange = aBooking().withFirstname("Hacker").build();

        int status = bookings.update(existing.bookingid(), attemptedChange, invalidToken())
                .statusCode();

        assertThat(status).isEqualTo(403);
        assertThat(bookings.get(existing.bookingid()).as(Booking.class))
                .as("booking must be unchanged")
                .isEqualTo(existing.booking());
    }

    @Story("Authorisation")
    @Severity(SeverityLevel.CRITICAL)
    @Test(
            groups = {"api", "regression"},
            description = "Deleting with an invalid token is forbidden")
    public void deleteWithInvalidTokenIsForbidden() {
        CreatedBooking existing = givenAnExistingBooking(aBooking().build());

        assertThat(bookings.delete(existing.bookingid(), invalidToken()).statusCode())
                .isEqualTo(403);
        assertThat(bookings.get(existing.bookingid()).statusCode())
                .as("booking must still exist")
                .isEqualTo(200);
    }

    @Story("Authentication")
    @Severity(SeverityLevel.CRITICAL)
    @Test(
            groups = {"api", "regression"},
            description = "Wrong credentials give no token")
    public void wrongCredentialsGiveNoToken() {
        // restful-booker answers 200 with a "reason"; a stricter API would answer 401.
        TokenResponse response = auth.createToken(TestUsers.unknownUser())
                .then()
                .statusCode(200)
                .extract()
                .as(TokenResponse.class);

        assertThat(response.token()).isNull();
        assertThat(response.reason()).isEqualTo("Bad credentials");
    }

    @DataProvider(name = "incompleteBookings")
    public Object[][] incompleteBookings() {
        return new Object[][] {
            {"without firstname", aBooking().withoutFirstname().build()},
            {"without booking dates", aBooking().withoutBookingDates().build()},
        };
    }

    @Story("Input validation")
    @Severity(SeverityLevel.NORMAL)
    @Test(
            groups = {"api", "regression"},
            dataProvider = "incompleteBookings",
            description = "A booking with a required field missing is rejected")
    public void bookingWithMissingFieldIsRejected(String scenario, Booking incomplete) {
        // restful-booker answers 500; a well-designed API would answer 400 Bad Request.
        // Either way: it must NOT be 200, and nothing may be created.
        var response = bookings.create(incomplete);
        if (response.statusCode() == 200) {
            rememberForCleanup(response.as(CreatedBooking.class).bookingid());
        }

        assertThat(response.statusCode()).as(scenario).isEqualTo(500);
    }
}
