package com.showcase.pages.saucedemo;

import com.showcase.pages.BasePage;
import com.showcase.support.Money;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;

/**
 * Checkout step 2 of 3: "Overview".
 *
 * WHY PAGE OBJECTS: the page turns "Item total: $39.98" into a BigDecimal, so
 * tests can do real arithmetic (item total + tax == total). A kickstart test
 * compares strings and breaks on the first format change.
 */
public class CheckoutOverviewPage extends BasePage {

    private static final By ITEM_NAMES = By.cssSelector("[data-test='inventory-item-name']");
    private static final By ITEM_TOTAL = By.cssSelector("[data-test='subtotal-label']");
    private static final By TAX = By.cssSelector("[data-test='tax-label']");
    private static final By TOTAL = By.cssSelector("[data-test='total-label']");
    private static final By FINISH_BUTTON = By.cssSelector("[data-test='finish']");

    public CheckoutOverviewPage() {
        waits.visible(FINISH_BUTTON);
    }

    public List<String> itemNames() {
        return getTexts(ITEM_NAMES);
    }

    public BigDecimal itemTotal() {
        return Money.parse(getText(ITEM_TOTAL));
    }

    public BigDecimal tax() {
        return Money.parse(getText(TAX));
    }

    public BigDecimal total() {
        return Money.parse(getText(TOTAL));
    }

    public CheckoutCompletePage finish() {
        click(FINISH_BUTTON);
        return new CheckoutCompletePage();
    }
}
