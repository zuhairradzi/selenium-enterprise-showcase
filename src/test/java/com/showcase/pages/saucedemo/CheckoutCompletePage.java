package com.showcase.pages.saucedemo;

import com.showcase.components.HeaderComponent;
import com.showcase.pages.BasePage;
import org.openqa.selenium.By;

/**
 * Checkout step 3 of 3: "Complete".
 *
 * WHY PAGE OBJECTS: the test asks confirmationMessage() and decides what is
 * correct. The page never asserts, so the same method serves a happy-path test
 * and a "message changed" test alike.
 */
public class CheckoutCompletePage extends BasePage {

    private static final By CONFIRMATION_HEADER = By.cssSelector("[data-test='complete-header']");
    private static final By BACK_HOME_BUTTON = By.cssSelector("[data-test='back-to-products']");

    public CheckoutCompletePage() {
        waits.visible(CONFIRMATION_HEADER);
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }

    public String confirmationMessage() {
        return getText(CONFIRMATION_HEADER);
    }

    public InventoryPage backToProducts() {
        click(BACK_HOME_BUTTON);
        return new InventoryPage();
    }
}
