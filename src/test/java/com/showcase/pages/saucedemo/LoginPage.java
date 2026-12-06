package com.showcase.pages.saucedemo;

import com.showcase.config.Config;
import com.showcase.data.models.Credentials;
import com.showcase.pages.BasePage;
import org.openqa.selenium.By;

/**
 * WHY PAGE OBJECTS: in a kickstart project every test repeats
 *   driver.findElement(By.id("user-name")).sendKeys("standard_user");
 * so one changed id breaks twenty tests. Here the locators are private to this
 * class, tests call loginAs(user), and a UI change is fixed in ONE place.
 *
 * Methods return the page you land on (fluent), so a test reads like the journey:
 *   new LoginPage().open().loginAs(user).addToCart(BACKPACK).header().openCart()
 */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.cssSelector("[data-test='username']");
    private static final By PASSWORD = By.cssSelector("[data-test='password']");
    private static final By LOGIN_BUTTON = By.cssSelector("[data-test='login-button']");
    private static final By ERROR = By.cssSelector("[data-test='error']");

    // No wait in the constructor: this page object is created BEFORE we navigate to it.

    public LoginPage open() {
        openUrl(Config.uiBaseUrl());
        return waitUntilLoaded();
    }

    /** Used when another page (e.g. logout) brings us here. */
    public LoginPage waitUntilLoaded() {
        waits.visible(LOGIN_BUTTON);
        return this;
    }

    /** Happy path: lands on the inventory. */
    public InventoryPage loginAs(Credentials credentials) {
        submit(credentials);
        return new InventoryPage();
    }

    /** Unhappy path: we stay here and the test reads errorMessage(). */
    public LoginPage loginExpectingError(Credentials credentials) {
        submit(credentials);
        waits.visible(ERROR);
        return this;
    }

    public String errorMessage() {
        return getText(ERROR);
    }

    public boolean isLoginFormShown() {
        return isDisplayed(LOGIN_BUTTON);
    }

    private void submit(Credentials credentials) {
        type(USERNAME, credentials.username());
        typeSecret(PASSWORD, credentials.password());
        click(LOGIN_BUTTON);
    }
}
