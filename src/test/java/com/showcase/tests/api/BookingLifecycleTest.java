package com.showcase.tests.api;

import static com.showcase.data.builders.BookingBuilder.aBooking;
import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.data.models.booker.Booking;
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
 * The full CRUD chain in ONE test: each step needs the previous one's id, so
 * splitting it into dependent tests would break "tests are independent".
 */
@Epic(Epics.BOOKING_API)
@Feature("Booking API")
public class BookingLifecycleTest extends BaseApiTest {

    @Story("Booking lifecycle")
    @Severity(SeverityLevel.BLOCKER)
    @Test(
            groups = {"api", "smoke"},
            description = "Create, read, update and delete a booking")
    public void bookingCanBeCreatedReadUpdatedAndDeleted() {
        // Create
        Booking original = aBooking().build();
        CreatedBooking created = givenAnExistingBooking(original);
        int id = created.bookingid();
        assertThat(created.booking()).isEqualTo(original);

        // Read
        Booking fetched = bookings.get(id).then().statusCode(200).extract().as(Booking.class);
        assertThat(fetched).isEqualTo(original);

        // Update
        String token = adminToken();
        Booking changed = aBooking()
                .withLastname(original.lastname() + "-updated")
                .withDepositPaid(false)
                .build();
        Booking updated = bookings.update(id, changed, token)
                .then()
                .statusCode(200)
                .extract()
                .as(Booking.class);
        assertThat(updated).isEqualTo(changed);
        assertThat(bookings.get(id).as(Booking.class)).isEqualTo(changed);

        // Delete (the API answers 201 Created to a delete - a known quirk of restful-booker)
        assertThat(bookings.delete(id, token).statusCode()).isEqualTo(201);
        assertThat(bookings.get(id).statusCode()).isEqualTo(404);
    }
}
