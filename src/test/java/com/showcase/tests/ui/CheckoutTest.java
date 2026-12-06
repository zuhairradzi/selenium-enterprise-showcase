package com.showcase.tests.ui;

import static com.showcase.data.SauceProduct.BACKPACK;
import static com.showcase.data.SauceProduct.ONESIE;
import static com.showcase.data.builders.CustomerDetailsBuilder.aCustomer;
import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.data.TestUsers;
import com.showcase.pages.saucedemo.CheckoutCompletePage;
import com.showcase.pages.saucedemo.CheckoutOverviewPage;
import com.showcase.pages.saucedemo.CheckoutPage;
import com.showcase.pages.saucedemo.InventoryPage;
import com.showcase.pages.saucedemo.LoginPage;
import com.showcase.reporting.Epics;
import com.showcase.tests.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import java.math.BigDecimal;
import org.testng.annotations.Test;

@Epic(Epics.ONLINE_SHOP)
@Feature("Checkout")
public class CheckoutTest extends BaseUiTest {

    @Story("Complete an order")
    @Severity(SeverityLevel.BLOCKER)
    @Test(
            groups = {"smoke", "ui"},
            description = "A customer can buy two products and the totals add up")
    public void customerCanCompleteAnOrder() {
        InventoryPage inventory = new LoginPage()
                .open()
                .loginAs(TestUsers.sauceStandardUser())
                .addToCart(BACKPACK)
                .addToCart(ONESIE);
        BigDecimal expectedItemTotal = inventory.priceOf(BACKPACK).add(inventory.priceOf(ONESIE));

        CheckoutOverviewPage overview = inventory
                .header()
                .openCart()
                .checkout()
                .fillDetails(aCustomer().build())
                .continueToOverview();

        assertThat(overview.itemNames()).containsExactlyInAnyOrder(BACKPACK.displayName(), ONESIE.displayName());
        assertThat(overview.itemTotal()).isEqualByComparingTo(expectedItemTotal);
        assertThat(overview.total()).isEqualByComparingTo(overview.itemTotal().add(overview.tax()));

        CheckoutCompletePage complete = overview.finish();
        assertThat(complete.confirmationMessage()).isEqualTo("Thank you for your order!");
        assertThat(complete.header().cartItemCount()).isZero();
    }

    @Story("Checkout validation")
    @Severity(SeverityLevel.NORMAL)
    @Test(
            groups = {"regression", "ui"},
            description = "Checkout refuses a customer without a postal code")
    public void postalCodeIsRequired() {
        CheckoutPage checkout = new LoginPage()
                .open()
                .loginAs(TestUsers.sauceStandardUser())
                .addToCart(BACKPACK)
                .header()
                .openCart()
                .checkout()
                .fillDetails(aCustomer().withoutPostalCode().build())
                .continueExpectingError();

        assertThat(checkout.errorMessage()).contains("Postal Code is required");
    }
}
