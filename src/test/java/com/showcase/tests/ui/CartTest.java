package com.showcase.tests.ui;

import static com.showcase.data.SauceProduct.BACKPACK;
import static com.showcase.data.SauceProduct.BIKE_LIGHT;
import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.data.TestUsers;
import com.showcase.pages.saucedemo.CartPage;
import com.showcase.pages.saucedemo.InventoryPage;
import com.showcase.pages.saucedemo.LoginPage;
import com.showcase.reporting.Epics;
import com.showcase.tests.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Epic(Epics.ONLINE_SHOP)
@Feature("Shopping cart")
public class CartTest extends BaseUiTest {

    @Story("Add to cart")
    @Severity(SeverityLevel.CRITICAL)
    @Test(
            groups = {"smoke", "ui"},
            description = "Added products show on the badge and in the cart")
    public void addedProductsAppearInCart() {
        InventoryPage inventory = new LoginPage()
                .open()
                .loginAs(TestUsers.sauceStandardUser())
                .addToCart(BACKPACK)
                .addToCart(BIKE_LIGHT);

        assertThat(inventory.header().cartItemCount()).isEqualTo(2);

        CartPage cart = inventory.header().openCart();
        assertThat(cart.itemNames()).containsExactlyInAnyOrder(BACKPACK.displayName(), BIKE_LIGHT.displayName());
    }

    @Story("Remove from cart")
    @Severity(SeverityLevel.NORMAL)
    @Test(
            groups = {"regression", "ui"},
            description = "Removing a product updates the cart and the badge")
    public void removingProductUpdatesCart() {
        CartPage cart = new LoginPage()
                .open()
                .loginAs(TestUsers.sauceStandardUser())
                .addToCart(BACKPACK)
                .addToCart(BIKE_LIGHT)
                .header()
                .openCart()
                .remove(BACKPACK);

        assertThat(cart.itemNames()).containsExactly(BIKE_LIGHT.displayName());
        assertThat(cart.header().cartItemCount()).isEqualTo(1);
    }

    @Story("Reset app state")
    @Severity(SeverityLevel.MINOR)
    @Test(
            groups = {"regression", "ui"},
            description = "Reset app state empties the cart")
    public void resetAppStateEmptiesCart() {
        InventoryPage inventory =
                new LoginPage().open().loginAs(TestUsers.sauceStandardUser()).addToCart(BACKPACK);

        inventory.header().resetAppState();

        assertThat(inventory.header().cartItemCount()).isZero();
    }
}
