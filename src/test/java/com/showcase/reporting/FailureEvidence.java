package com.showcase.reporting;

import static io.qameta.allure.AttachmentOptions.withFileExtension;

import com.showcase.support.PageLoadCheck;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * WHY THIS EXISTS: TestNG tests (FailureArtifactsListener) and Cucumber
 * scenarios (Hooks) must produce the SAME evidence on failure. One helper,
 * two callers - instead of two copies that slowly drift apart.
 *
 * Attaches: screenshot, page source, browser console log.
 * Each part is independent: if one fails (e.g. the browser crashed) the others are still tried.
 *
 * Also answers "was this the network?": if the browser shows its own "site can't be
 * reached" page, or the console shows the site's OWN files failing to load
 * (net::ERR_...), the page never rendered and the test is not to blame.
 */
public final class FailureEvidence {

    private static final Logger log = LoggerFactory.getLogger(FailureEvidence.class);

    private FailureEvidence() {}

    /** @return the console line proving a network failure on the site under test, if there is one */
    public static Optional<String> attachAll(WebDriver driver) {
        attachScreenshot(driver);
        attachPageSource(driver);
        String consoleLog = attachConsoleLog(driver);
        return PageLoadCheck.browserErrorPage(driver)
                .or(() -> networkFailureOnSiteUnderTest(consoleLog, hostOf(driver)));
    }

    /** Third-party noise (fonts, analytics) does not count: only the site's own resources. */
    public static Optional<String> networkFailureOnSiteUnderTest(String consoleLog, String host) {
        return Arrays.stream(consoleLog.split("\\R"))
                .filter(line -> line.contains("net::ERR_") && !host.isEmpty() && line.contains("://" + host + "/"))
                .findFirst();
    }

    private static String hostOf(WebDriver driver) {
        try {
            String host = URI.create(driver.getCurrentUrl()).getHost();
            return host == null ? "" : host;
        } catch (RuntimeException e) {
            return "";
        }
    }

    private static void attachScreenshot(WebDriver driver) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.attachment("Screenshot", "image/png", new ByteArrayInputStream(png), withFileExtension("png"));
        } catch (RuntimeException e) {
            log.warn("Could not take screenshot: {}", e.getMessage());
        }
    }

    private static void attachPageSource(WebDriver driver) {
        try {
            Allure.attachment("Page source", "text/html", driver.getPageSource(), withFileExtension("html"));
        } catch (RuntimeException e) {
            log.warn("Could not read page source: {}", e.getMessage());
        }
    }

    private static String attachConsoleLog(WebDriver driver) {
        String consoleLog;
        try {
            consoleLog = driver.manage().logs().get(LogType.BROWSER).getAll().stream()
                    .map(LogEntry::toString)
                    .collect(Collectors.joining(System.lineSeparator()));
            if (consoleLog.isBlank()) {
                consoleLog = "(browser console was empty)";
            }
        } catch (RuntimeException e) {
            // Firefox (geckodriver) does not support the classic log endpoint.
            consoleLog = "Console log not available for this browser: "
                    + e.getClass().getSimpleName();
        }
        Allure.attachment("Browser console log", "text/plain", consoleLog, withFileExtension("txt"));
        return consoleLog;
    }
}
