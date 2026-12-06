package com.showcase.tests;

import com.showcase.api.booker.AuthClient;
import com.showcase.api.booker.BookingClient;
import com.showcase.data.TestUsers;
import com.showcase.data.models.booker.Booking;
import com.showcase.data.models.booker.CreatedBooking;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;

/**
 * WHY THIS EXISTS: tests create their OWN data and clean it up afterwards, so
 * they never depend on each other and leave the shared system as they found it.
 *
 * WHY ThreadLocal: TestNG shares one instance of a test class across parallel
 * methods, so a plain List field would mix up the bookings of two threads.
 */
public abstract class BaseApiTest {

    private static final Logger log = LoggerFactory.getLogger(BaseApiTest.class);

    protected final AuthClient auth = new AuthClient();
    protected final BookingClient bookings = new BookingClient();

    private final ThreadLocal<List<Integer>> createdBookingIds = ThreadLocal.withInitial(ArrayList::new);

    /** Precondition helper: creates a booking and remembers it for clean-up. */
    protected CreatedBooking givenAnExistingBooking(Booking booking) {
        CreatedBooking created =
                bookings.create(booking).then().statusCode(200).extract().as(CreatedBooking.class);
        rememberForCleanup(created.bookingid());
        return created;
    }

    protected void rememberForCleanup(int bookingId) {
        createdBookingIds.get().add(bookingId);
    }

    protected String adminToken() {
        return auth.tokenFor(TestUsers.bookerAdmin());
    }

    /** Best effort: a booking the test already deleted simply answers 404/405. */
    @AfterMethod(alwaysRun = true)
    public void deleteCreatedBookings() {
        List<Integer> ids = createdBookingIds.get();
        if (!ids.isEmpty()) {
            String token = adminToken();
            ids.forEach(id -> log.info(
                    "Clean-up: delete booking {} -> {}",
                    id,
                    bookings.delete(id, token).statusCode()));
        }
        createdBookingIds.remove();
    }
}
