package com.showcase.pages.platform;

import com.showcase.config.Config;
import com.showcase.data.models.platform.ContactMessage;
import com.showcase.pages.BasePage;
import java.util.List;
import org.openqa.selenium.By;

/**
 * The B&B's public home page. Only the contact form is modelled - a page object
 * covers what tests use, not every pixel of the page.
 *
 * The form uses data-testid attributes: the most stable locators there are,
 * because they exist only for tests and nobody restyles them away.
 */
public class PlatformHomePage extends BasePage {

    private static final By NAME = By.cssSelector("[data-testid='ContactName']");
    private static final By EMAIL = By.cssSelector("[data-testid='ContactEmail']");
    private static final By PHONE = By.cssSelector("[data-testid='ContactPhone']");
    private static final By SUBJECT = By.cssSelector("[data-testid='ContactSubject']");
    private static final By MESSAGE = By.cssSelector("[data-testid='ContactDescription']");
    private static final By SUBMIT =
            By.xpath("//form[.//*[@data-testid='ContactName']]//button[normalize-space()='Submit']");
    private static final By CONFIRMATION =
            By.xpath("//*[self::h2 or self::h3][contains(., 'Thanks for getting in touch')]");
    private static final By VALIDATION_ERRORS = By.cssSelector(".alert-danger p");

    // No wait in the constructor: created before we navigate (same pattern as LoginPage).

    public PlatformHomePage open() {
        openUrl(Config.platformBaseUrl());
        waits.visible(NAME);
        return this;
    }

    /** Fills and submits the contact form; we stay on this page and read the outcome. */
    public PlatformHomePage sendContactMessage(ContactMessage message) {
        type(NAME, message.name());
        type(EMAIL, message.email());
        type(PHONE, message.phone());
        type(SUBJECT, message.subject());
        type(MESSAGE, message.description());
        click(SUBMIT);
        return this;
    }

    /** Waits for the thank-you text that replaces the form after a successful submit. */
    public String confirmationMessage() {
        return getText(CONFIRMATION);
    }

    public List<String> validationErrors() {
        return getTexts(VALIDATION_ERRORS);
    }
}
