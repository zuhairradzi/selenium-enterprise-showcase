package com.showcase.pages.saucedemo;

import com.showcase.components.HeaderComponent;
import com.showcase.data.SauceProduct;
import com.showcase.pages.BasePage;
import com.showcase.support.Money;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;

/**
 * WHY PAGE OBJECTS: the page object returns FACTS (item names, prices) and the
 * test decides if they are right. Kickstart tests mix finding, clicking and
 * asserting in one blob, so nobody can reuse "read the cart" in a second test.
 */
public class CartPage extends BasePage {

    private static final By CART_LIST = By.cssSelector("[data-test='cart-list']");
    private static final By ITEM_NAMES = By.cssSelector("[data-test='inventory-item-name']");
    private static final By ITEM_PRICES = By.cssSelector("[data-test='inventory-item-price']");
    private static final By CHECKOUT_BUTTON = By.cssSelector("[data-test='checkout']");
    private static final By CONTINUE_SHOPPING_BUTTON = By.cssSelector("[data-test='continue-shopping']");

    public CartPage() {
        waits.visible(CART_LIST);
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }

    public List<String> itemNames() {
        return getTexts(ITEM_NAMES);
    }

    public List<BigDecimal> itemPrices() {
        return getTexts(ITEM_PRICES).stream().map(Money::parse).toList();
    }

    public CartPage remove(SauceProduct product) {
        By removeButton = ProductLocators.buttonFor(product, "Remove");
        click(removeButton);
        waits.invisible(removeButton);
        return this;
    }

    public InventoryPage continueShopping() {
        click(CONTINUE_SHOPPING_BUTTON);
        return new InventoryPage();
    }

    public CheckoutPage checkout() {
        click(CHECKOUT_BUTTON);
        return new CheckoutPage();
    }
}
