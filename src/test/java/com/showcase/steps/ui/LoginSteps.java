package com.showcase.steps.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.data.TestUsers;
import com.showcase.data.models.Credentials;
import com.showcase.pages.saucedemo.LoginPage;
import com.showcase.steps.context.UiContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * WHY THIN STEPS: a step is one line of glue - call a page object, store the
 * result in the context, or assert. All Selenium knowledge stays in the pages,
 * so TestNG tests and Cucumber scenarios share the exact same page objects.
 */
public class LoginSteps {

    private final UiContext ui;

    public LoginSteps(UiContext ui) {
        this.ui = ui;
    }

    @Given("the shopper is on the login page")
    public void theShopperIsOnTheLoginPage() {
        ui.loginPage(new LoginPage().open());
    }

    @Given("the shopper is logged in as the standard user")
    public void theShopperIsLoggedInAsTheStandardUser() {
        theShopperIsOnTheLoginPage();
        theShopperLogsInAsTheStandardUser();
    }

    @Given("the shopper logs in as the standard user")
    public void theShopperLogsInAsTheStandardUser() {
        ui.inventoryPage(ui.loginPage().loginAs(TestUsers.sauceStandardUser()));
    }

    @When("the shopper logs in with a {word} username and a {word} password")
    public void theShopperLogsInWith(String usernameKind, String passwordKind) {
        Credentials attempt = TestUsers.loginAttempt(usernameKind, passwordKind);
        ui.loginPage().loginExpectingError(attempt);
    }

    @When("the shopper logs out")
    public void theShopperLogsOut() {
        ui.loginPage(ui.inventoryPage().header().logout());
    }

    @Then("the product list is shown")
    public void theProductListIsShown() {
        assertThat(ui.inventoryPage().title()).isEqualTo("Products");
    }

    @Then("the login error says {string}")
    public void theLoginErrorSays(String expectedMessage) {
        assertThat(ui.loginPage().errorMessage()).contains(expectedMessage);
    }

    @Then("the login form is shown")
    public void theLoginFormIsShown() {
        assertThat(ui.loginPage().isLoginFormShown()).isTrue();
    }
}
