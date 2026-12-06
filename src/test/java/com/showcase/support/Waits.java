package com.showcase.support;

import com.showcase.config.Config;
import java.time.Duration;
import java.util.function.Function;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * WHY THIS EXISTS: Thread.sleep(3000) is either too long (slow suite) or too
 * short (flaky suite). An explicit wait polls until the condition is true and
 * continues immediately - or fails with a message saying WHAT it waited for.
 *
 * The timeout comes from config (timeout.explicit), never from the test.
 */
public final class Waits {

    private final WebDriverWait wait;

    public Waits(WebDriver driver) {
        this(driver, Config.explicitTimeout());
    }

    public Waits(WebDriver driver, Duration timeout) {
        this.wait = new WebDriverWait(driver, timeout);
        // Re-rendering frameworks replace elements; retry instead of failing on a stale reference.
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    public WebElement visible(By locator) {
        return until(ExpectedConditions.visibilityOfElementLocated(locator), "element to be visible: " + locator);
    }

    public WebElement clickable(By locator) {
        return until(ExpectedConditions.elementToBeClickable(locator), "element to be clickable: " + locator);
    }

    public boolean invisible(By locator) {
        return until(ExpectedConditions.invisibilityOfElementLocated(locator), "element to disappear: " + locator);
    }

    public boolean urlContains(String fragment) {
        return until(ExpectedConditions.urlContains(fragment), "URL to contain '" + fragment + "'");
    }

    public boolean textPresent(By locator, String text) {
        return until(
                ExpectedConditions.textToBePresentInElementLocated(locator, text), "text '" + text + "' in " + locator);
    }

    /** Any custom condition. The description appears in the timeout message. */
    public <T> T until(Function<WebDriver, T> condition, String description) {
        return wait.withMessage("Timed out waiting for " + description).until(condition);
    }
}
