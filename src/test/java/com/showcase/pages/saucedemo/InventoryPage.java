package com.showcase.pages.saucedemo;

import com.showcase.components.HeaderComponent;
import com.showcase.data.SauceProduct;
import com.showcase.pages.BasePage;
import com.showcase.support.Money;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;

/**
 * WHY PAGE OBJECTS: the kickstart test hunts for "the 3rd button on the page".
 * Here a test says addToCart(SauceProduct.BACKPACK) - the HOW (an XPath through
 * the product card) is hidden in this class and can change without touching tests.
 *
 * The constructor waits for the product list, so receiving an InventoryPage
 * means you really are on the inventory.
 */
public class InventoryPage extends BasePage {

    private static final By TITLE = By.cssSelector("[data-test='title']");
    private static final By INVENTORY_LIST = By.cssSelector("[data-test='inventory-list']");
    private static final By PRODUCT_NAMES = By.cssSelector("[data-test='inventory-item-name']");
    private static final By PRODUCT_PRICES = By.cssSelector("[data-test='inventory-item-price']");
    private static final By SORT_DROPDOWN = By.cssSelector("[data-test='product-sort-container']");
    private static final String PRICE_OF_PRODUCT =
            "//*[@data-test='inventory-item'][.//*[@data-test='inventory-item-name'][normalize-space()='%s']]"
                    + "//*[@data-test='inventory-item-price']";

    /** The site's own option values, named for humans. */
    public enum SortOrder {
        NAME_A_TO_Z("az"),
        NAME_Z_TO_A("za"),
        PRICE_LOW_TO_HIGH("lohi"),
        PRICE_HIGH_TO_LOW("hilo");

        private final String optionValue;

        SortOrder(String optionValue) {
            this.optionValue = optionValue;
        }
    }

    public InventoryPage() {
        waits.visible(INVENTORY_LIST);
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }

    public String title() {
        return getText(TITLE);
    }

    public InventoryPage addToCart(SauceProduct product) {
        click(ProductLocators.buttonFor(product, "Add to cart"));
        return this;
    }

    public InventoryPage removeFromCart(SauceProduct product) {
        click(ProductLocators.buttonFor(product, "Remove"));
        return this;
    }

    public InventoryPage sortBy(SortOrder order) {
        selectByValue(SORT_DROPDOWN, order.optionValue);
        return this;
    }

    public List<String> productNames() {
        return getTexts(PRODUCT_NAMES);
    }

    public List<BigDecimal> productPrices() {
        return getTexts(PRODUCT_PRICES).stream().map(Money::parse).toList();
    }

    public BigDecimal priceOf(SauceProduct product) {
        return Money.parse(getText(By.xpath(PRICE_OF_PRODUCT.formatted(product.displayName()))));
    }
}
