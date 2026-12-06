package com.showcase.pages.saucedemo;

import com.showcase.components.HeaderComponent;
import com.showcase.data.models.CustomerDetails;
import com.showcase.pages.BasePage;
import org.openqa.selenium.By;

/**
 * Checkout step 1 of 3: "Your Information".
 *
 * WHY PAGE OBJECTS: the form is filled from ONE CustomerDetails object built by a
 * builder. The kickstart version types "John", "Doe", "12345" inline in every
 * test - and when a field is added, every test must change. Here: one method.
 *
 * Steps 2 and 3 are their own small pages (CheckoutOverviewPage,
 * CheckoutCompletePage): one class per screen keeps each class short.
 */
public class CheckoutPage extends BasePage {

    private static final By FIRST_NAME = By.cssSelector("[data-test='firstName']");
    private static final By LAST_NAME = By.cssSelector("[data-test='lastName']");
    private static final By POSTAL_CODE = By.cssSelector("[data-test='postalCode']");
    private static final By CONTINUE_BUTTON = By.cssSelector("[data-test='continue']");
    private static final By CANCEL_BUTTON = By.cssSelector("[data-test='cancel']");
    private static final By ERROR = By.cssSelector("[data-test='error']");

    public CheckoutPage() {
        waits.visible(FIRST_NAME);
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }

    public CheckoutPage fillDetails(CustomerDetails customer) {
        type(FIRST_NAME, customer.firstName());
        type(LAST_NAME, customer.lastName());
        type(POSTAL_CODE, customer.postalCode());
        return this;
    }

    public CheckoutOverviewPage continueToOverview() {
        click(CONTINUE_BUTTON);
        return new CheckoutOverviewPage();
    }

    /** Unhappy path: the form rejects the input and we stay here. */
    public CheckoutPage continueExpectingError() {
        click(CONTINUE_BUTTON);
        waits.visible(ERROR);
        return this;
    }

    public String errorMessage() {
        return getText(ERROR);
    }

    public CartPage cancel() {
        click(CANCEL_BUTTON);
        return new CartPage();
    }
}
