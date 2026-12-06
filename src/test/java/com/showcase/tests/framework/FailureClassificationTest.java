package com.showcase.tests.framework;

import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.reporting.Epics;
import com.showcase.reporting.FailureEvidence;
import com.showcase.reporting.InfrastructureFailures;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import java.net.ConnectException;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;
import org.testng.annotations.Test;

/**
 * The rule that sends a failure to "Infrastructure problems" instead of "Test defects"
 * must be right in BOTH directions: a wrong "infra" label hides real bugs.
 */
@Epic(Epics.FRAMEWORK)
@Feature("Failure evidence")
public class FailureClassificationTest {

    private static final String HOST = "automationintesting.online";

    @Story("Infrastructure or test?")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "framework", description = "The site's own file failing to load counts as infrastructure")
    public void ownResourceFailingToLoadIsInfrastructure() {
        String console =
                "[SEVERE] https://automationintesting.online/_next/chunk.js - Failed to load resource: net::ERR_CONNECTION_CLOSED";

        assertThat(FailureEvidence.networkFailureOnSiteUnderTest(console, HOST)).isPresent();
    }

    @Story("Infrastructure or test?")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "framework", description = "Third-party noise or a clean console does not excuse a failure")
    public void thirdPartyNoiseIsNotInfrastructure() {
        String console =
                "[SEVERE] https://fonts.googleapis.com/css - Failed to load resource: net::ERR_CONNECTION_RESET"
                        + System.lineSeparator() + "[WARNING] https://automationintesting.online/ - preload not used";

        assertThat(FailureEvidence.networkFailureOnSiteUnderTest(console, HOST)).isEmpty();
        assertThat(FailureEvidence.networkFailureOnSiteUnderTest("(browser console was empty)", HOST))
                .isEmpty();
    }

    @Story("Retry policy")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = "framework", description = "Network and Grid failures are retried, even when wrapped")
    public void infrastructureFailuresAreRetried() {
        assertThat(InfrastructureFailures.isInfrastructure(
                        new WebDriverException("unknown error: net::ERR_CONNECTION_RESET")))
                .isTrue();
        assertThat(InfrastructureFailures.isInfrastructure(
                        new WebDriverException("wrapped", new ConnectException("Connection refused"))))
                .isTrue();
        assertThat(InfrastructureFailures.isInfrastructure(
                        new SessionNotCreatedException("Could not start a new session")))
                .isTrue();
        assertThat(InfrastructureFailures.isInfrastructure(
                        new AssertionError("Expected status code <200> but was <503>.")))
                .as("503 from a server we do not own")
                .isTrue();
    }

    @Story("Retry policy")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = "framework", description = "Product and test defects are never retried")
    public void productAndTestDefectsAreNeverRetried() {
        assertThat(InfrastructureFailures.isInfrastructure(
                        new AssertionError("expected: \"Swag Labs\" but was: \"x\"")))
                .isFalse();
        assertThat(InfrastructureFailures.isInfrastructure(
                        new AssertionError("Expected status code <200> but was <404>.")))
                .isFalse();
        assertThat(InfrastructureFailures.isInfrastructure(
                        new TimeoutException("Timed out waiting for element to be visible: By.id: wrong")))
                .as("a wrong locator is a test defect")
                .isFalse();
        assertThat(InfrastructureFailures.isInfrastructure(new NullPointerException()))
                .isFalse();
    }
}
