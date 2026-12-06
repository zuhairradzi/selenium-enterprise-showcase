package com.showcase.tests.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.data.CsvData;
import com.showcase.data.TestUsers;
import com.showcase.pages.saucedemo.InventoryPage;
import com.showcase.pages.saucedemo.LoginPage;
import com.showcase.reporting.Epics;
import com.showcase.tests.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic(Epics.ONLINE_SHOP)
@Feature("Login")
public class LoginTest extends BaseUiTest {

    @Story("Valid login")
    @Severity(SeverityLevel.BLOCKER)
    @Test(
            groups = {"smoke", "ui"},
            description = "A valid user lands on the product list")
    public void validUserLandsOnProducts() {
        InventoryPage inventory = new LoginPage().open().loginAs(TestUsers.sauceStandardUser());

        assertThat(inventory.title()).isEqualTo("Products");
    }

    /** WHY CSV: a new rejection case is one new line in testdata/login-rejections.csv - no code change. */
    @DataProvider(name = "loginRejections", parallel = true)
    public Object[][] loginRejections() {
        return CsvData.rows("login-rejections.csv");
    }

    @Story("Rejected login")
    @Severity(SeverityLevel.CRITICAL)
    @Test(
            groups = {"regression", "ui"},
            dataProvider = "loginRejections",
            description = "Invalid logins are rejected with a clear message")
    public void invalidLoginIsRejected(
            String scenario, String usernameKind, String passwordKind, String expectedError) {
        LoginPage loginPage =
                new LoginPage().open().loginExpectingError(TestUsers.loginAttempt(usernameKind, passwordKind));

        assertThat(loginPage.errorMessage()).as(scenario).contains(expectedError);
    }

    @Story("Logout")
    @Severity(SeverityLevel.NORMAL)
    @Test(
            groups = {"regression", "ui"},
            description = "Logging out returns to the login form")
    public void userCanLogOut() {
        LoginPage loginPage = new LoginPage()
                .open()
                .loginAs(TestUsers.sauceStandardUser())
                .header()
                .logout();

        assertThat(loginPage.isLoginFormShown()).isTrue();
    }
}
