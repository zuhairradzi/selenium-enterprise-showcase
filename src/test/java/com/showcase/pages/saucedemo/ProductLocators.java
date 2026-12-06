package com.showcase.pages.saucedemo;

import com.showcase.data.SauceProduct;
import org.openqa.selenium.By;

/**
 * Inventory and cart render products with the same markup. The "button inside
 * the card of product X" locator lives here once. Package-private: tests can't see it.
 */
final class ProductLocators {

    private static final String BUTTON_IN_PRODUCT_CARD =
            "//*[@data-test='inventory-item'][.//*[@data-test='inventory-item-name'][normalize-space()='%s']]"
                    + "//button[normalize-space()='%s']";

    private ProductLocators() {}

    static By buttonFor(SauceProduct product, String buttonText) {
        return By.xpath(BUTTON_IN_PRODUCT_CARD.formatted(product.displayName(), buttonText));
    }
}
