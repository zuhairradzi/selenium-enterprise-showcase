package com.showcase.support;

import java.util.Optional;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/**
 * WHY THIS EXISTS: when a site is unreachable, Chrome and Edge do NOT throw from
 * driver.get() - they show their own "This site can't be reached" page. The test then
 * waits 10 s for a login button that will never come and fails as "wait timed out",
 * which looks like a broken locator (a TEST defect).
 *
 * Checking right after navigation fails fast, with a message that says what really
 * happened (net::ERR_...). allure/categories.json files it under "Infrastructure problems".
 * Firefox error pages are not detected (different markup) - they still fail, just slower.
 */
public final class PageLoadCheck {

    private static final String ERROR_CODE_SCRIPT =
            "const e = document.querySelector('#main-frame-error .error-code'); return e ? e.textContent : null;";

    private PageLoadCheck() {}

    /** @return e.g. "net::ERR_CONNECTION_RESET at https://..." if the browser shows its network error page */
    public static Optional<String> browserErrorPage(WebDriver driver) {
        try {
            Object code = ((JavascriptExecutor) driver).executeScript(ERROR_CODE_SCRIPT);
            return Optional.ofNullable(code)
                    .map(c -> "net::" + c.toString().replaceFirst("^net::", "") + " at " + driver.getCurrentUrl());
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    public static void requireLoaded(WebDriver driver, String url) {
        browserErrorPage(driver).ifPresent(error -> {
            throw new EnvironmentUnavailableException("Could not load " + url + " - " + error);
        });
    }

    /** The environment, not the product or the test, is at fault. */
    public static final class EnvironmentUnavailableException extends RuntimeException {
        public EnvironmentUnavailableException(String message) {
            super(message);
        }
    }
}
