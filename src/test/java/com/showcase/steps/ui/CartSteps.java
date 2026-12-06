package com.showcase.steps.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.data.SauceProduct;
import com.showcase.steps.context.UiContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Thin steps for the cart. The page objects (InventoryPage, CartPage, HeaderComponent)
 * are the same ones the TestNG CartTest uses - BDD is a second way to DRIVE them,
 * not a second framework.
 */
public class CartSteps {

    private final UiContext ui;
    private final List<SauceProduct> addedProducts = new ArrayList<>();

    public CartSteps(UiContext ui) {
        this.ui = ui;
    }

    @Given("the shopper adds these products to the cart:")
    public void theShopperAddsTheseProducts(List<String> productNames) {
        productNames.stream().map(SauceProduct::fromDisplayName).forEach(this::add);
    }

    @When("the shopper adds {int} different products to the cart")
    public void theShopperAddsDifferentProducts(int count) {
        Arrays.stream(SauceProduct.values()).limit(count).forEach(this::add);
    }

    @When("the shopper removes {string} from the cart")
    public void theShopperRemovesFromTheCart(String productName) {
        ui.cartPage(ui.inventoryPage().header().openCart().remove(SauceProduct.fromDisplayName(productName)));
    }

    @Then("the cart badge shows {int}")
    public void theCartBadgeShows(int expectedCount) {
        assertThat(ui.inventoryPage().header().cartItemCount()).isEqualTo(expectedCount);
    }

    @Then("the cart contains exactly the added products")
    public void theCartContainsExactlyTheAddedProducts() {
        List<String> expected =
                addedProducts.stream().map(SauceProduct::displayName).toList();
        assertThat(ui.inventoryPage().header().openCart().itemNames()).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Then("the cart contains only {string}")
    public void theCartContainsOnly(String productName) {
        assertThat(ui.cartPage().itemNames()).containsExactly(productName);
    }

    private void add(SauceProduct product) {
        ui.inventoryPage().addToCart(product);
        addedProducts.add(product);
    }
}
