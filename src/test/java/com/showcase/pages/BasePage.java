package com.showcase.pages;

import com.showcase.driver.DriverFactory;
import com.showcase.support.PageLoadCheck;
import com.showcase.support.Waits;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * WHY THIS EXISTS: every page needs the same safe actions. Writing them once means
 *  - every action waits properly (no sleeps, no flaky "element not found"),
 *  - every action is logged to the log file AND shown as a step in Allure,
 *  - page objects stay tiny: locators + intent-revealing methods.
 *
 * RULE: page objects never assert. They do things and return facts;
 * the test decides what is right or wrong.
 */
public abstract class BasePage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final Waits waits;

    protected BasePage() {
        this.driver = DriverFactory.getDriver();
        this.waits = new Waits(driver);
    }

    @Step("Open {url}")
    protected void openUrl(String url) {
        log.info("Open {}", url);
        driver.get(url);
        PageLoadCheck.requireLoaded(driver, url); // site down? say so now, not after a 10 s wait
    }

    /**
     * Safe click: retries until the click actually lands, within the explicit timeout.
     * Covers the classic flaky cases - element not yet clickable, an overlay still
     * fading out, or the element being re-rendered mid-click.
     */
    @Step("Click {locator}")
    protected void click(By locator) {
        log.info("Click {}", locator);
        waits.until(
                d -> {
                    try {
                        WebElement element = d.findElement(locator);
                        if (!element.isDisplayed() || !element.isEnabled()) {
                            return false;
                        }
                        scrollToCenterInstantly(element);
                        element.click();
                        return true;
                    } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
                        return false;
                    }
                },
                "a successful click on " + locator);
    }

    /**
     * Sites with CSS "scroll-behavior: smooth" keep the element MOVING while WebDriver
     * clicks, so the click hits whatever slides under the pointer. Scrolling instantly
     * to the centre first also keeps the element clear of sticky headers and footers.
     */
    private void scrollToCenterInstantly(WebElement element) {
        ((JavascriptExecutor) driver)
                .executeScript(
                        "arguments[0].scrollIntoView({block: 'center', inline: 'center', behavior: 'instant'});",
                        element);
    }

    @Step("Type '{text}' into {locator}")
    protected void type(By locator, String text) {
        log.info("Type '{}' into {}", text, locator);
        WebElement field = waits.visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    /**
     * Same as type(), but the value never reaches the log or the report.
     * Not an @Step on purpose: Allure would store every parameter in its result
     * files, even "hidden" ones. Allure.step(name, ...) records only the name.
     */
    protected void typeSecret(By locator, String secret) {
        Allure.step("Type ***** into " + locator, () -> {
            log.info("Type ***** into {}", locator);
            WebElement field = waits.visible(locator);
            field.clear();
            field.sendKeys(secret);
        });
    }

    @Step("Read text of {locator}")
    protected String getText(By locator) {
        String text = waits.visible(locator).getText().trim();
        log.info("Read '{}' from {}", text, locator);
        return text;
    }

    /** Texts of every matching element, in page order. Empty list if none (e.g. an empty cart). */
    @Step("Read all texts of {locator}")
    protected List<String> getTexts(By locator) {
        List<String> texts = driver.findElements(locator).stream()
                .map(element -> element.getText().trim())
                .toList();
        log.info("Read {} from {}", texts, locator);
        return texts;
    }

    @Step("Select '{value}' in {locator}")
    protected void selectByValue(By locator, String value) {
        log.info("Select '{}' in {}", value, locator);
        new Select(waits.visible(locator)).selectByValue(value);
    }

    /** Immediate check, no waiting - for "is it there right now?" questions. */
    protected boolean isDisplayed(By locator) {
        try {
            List<WebElement> elements = driver.findElements(locator);
            boolean displayed = !elements.isEmpty() && elements.get(0).isDisplayed();
            log.debug("{} displayed: {}", locator, displayed);
            return displayed;
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String title() {
        return driver.getTitle();
    }
}
