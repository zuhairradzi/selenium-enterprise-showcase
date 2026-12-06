package com.showcase.steps;

import com.showcase.api.booker.AuthClient;
import com.showcase.api.booker.BookingClient;
import com.showcase.data.TestUsers;
import com.showcase.driver.DriverFactory;
import com.showcase.reporting.FailureEvidence;
import com.showcase.steps.context.ApiContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * WHY THIS EXISTS: the Cucumber twin of BaseUiTest / BaseApiTest. Set-up and
 * tear-down live here, so feature files only describe behaviour.
 *
 * Tag-scoped hooks: only @ui scenarios get a browser; API scenarios stay fast.
 */
public class Hooks {

    private static final Logger log = LoggerFactory.getLogger(Hooks.class);
    private static final String EPIC_TAG = "@epic=";

    private final ApiContext apiContext;
    private final AuthClient auth;
    private final BookingClient bookings;

    /** PicoContainer injects these; ApiContext is the same instance the steps use. */
    public Hooks(ApiContext apiContext, AuthClient auth, BookingClient bookings) {
        this.apiContext = apiContext;
        this.auth = auth;
        this.bookings = bookings;
    }

    /**
     * WHY: allure-cucumber7 maps @severity=, @owner=, @issue= tags itself, but has no
     * epic tag. A feature-level @epic=... tag puts BDD scenarios under the same Epic
     * as the TestNG tests (see reporting/Epics), so Allure's Behaviors tab is one tree.
     */
    @Before(order = 0)
    public void labelEpic(Scenario scenario) {
        scenario.getSourceTagNames().stream()
                .filter(tag -> tag.startsWith(EPIC_TAG))
                .findFirst()
                .ifPresent(tag -> Allure.epic(tag.substring(EPIC_TAG.length())));
    }

    @Before("@ui")
    public void startBrowser(Scenario scenario) {
        log.info("Scenario '{}' - starting browser", scenario.getName());
        DriverFactory.startDriver();
    }

    /** Evidence first (browser still open), then always close the browser. */
    @After("@ui")
    public void collectEvidenceAndCloseBrowser(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                log.error("Scenario '{}' failed - attaching browser evidence", scenario.getName());
                DriverFactory.currentDriver().ifPresent(FailureEvidence::attachAll);
            }
        } finally {
            DriverFactory.quitDriver();
        }
    }

    /** Leave the shared API as we found it. Already-deleted bookings just answer 404/405. */
    @After("@api")
    public void deleteCreatedBookings() {
        List<Integer> ids = apiContext.bookingsToDelete();
        if (!ids.isEmpty()) {
            String token = auth.tokenFor(TestUsers.bookerAdmin());
            ids.forEach(id -> log.info(
                    "Clean-up: delete booking {} -> {}",
                    id,
                    bookings.delete(id, token).statusCode()));
        }
    }
}
