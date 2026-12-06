package com.showcase.tests.framework;

import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.config.Config;
import com.showcase.driver.DriverFactory;
import com.showcase.reporting.Epics;
import com.showcase.support.Waits;
import com.showcase.tests.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

/**
 * CLASSROOM DEMO - every test here fails ON PURPOSE, one per Allure category
 * (see src/test/resources/allure/categories.json). Group "demo" is excluded from
 * every normal run. Run it with:
 *   mvn clean test -Dgroups=demo -Dexclude.groups=none -Dcucumber.filter.tags=@none
 *   mvn allure:serve
 * Then open Categories: one product defect, one test defect, one infrastructure problem.
 */
@Epic(Epics.FRAMEWORK)
@Feature("Failure evidence")
public class FailureEvidenceDemoTest extends BaseUiTest {

    private static final String UNREACHABLE_ENVIRONMENT = "https://environment-is-down.invalid/";

    @Story("Classroom demo")
    @Severity(SeverityLevel.TRIVIAL)
    @Test(groups = "demo", description = "Demo: an assertion fails -> Product defects")
    public void productDefectDemo() {
        WebDriver driver = DriverFactory.getDriver();
        driver.get(Config.uiBaseUrl());
        // Put something in the browser console so the console attachment is not empty.
        ((JavascriptExecutor) driver).executeScript("console.error('Demo: this error appears in the report')");

        assertThat(driver.getTitle())
                .as("page title (wrong on purpose for the demo)")
                .isEqualTo("A title this page does not have");
    }

    @Story("Classroom demo")
    @Severity(SeverityLevel.TRIVIAL)
    @Test(groups = "demo", description = "Demo: a locator is wrong -> Test defects")
    public void testDefectDemo() {
        WebDriver driver = DriverFactory.getDriver();
        driver.get(Config.uiBaseUrl());

        new Waits(driver).visible(By.id("a-locator-that-was-never-right"));
    }

    @Story("Classroom demo")
    @Severity(SeverityLevel.TRIVIAL)
    @Test(groups = "demo", description = "Demo: the environment is unreachable -> Infrastructure problems")
    public void infrastructureProblemDemo() {
        // ".invalid" is reserved (RFC 2606) and never resolves: the same error a CI agent
        // gets when DNS, VPN or the test environment is down.
        WebDriver driver = DriverFactory.getDriver();
        driver.get(UNREACHABLE_ENVIRONMENT);

        new Waits(driver).visible(By.cssSelector("[data-test='login-button']"));
    }
}
