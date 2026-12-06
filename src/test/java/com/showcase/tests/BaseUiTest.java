package com.showcase.tests;

import com.showcase.driver.DriverFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * WHY THIS EXISTS: every UI test gets a fresh browser and always gives it back.
 * A fresh browser per test = no leftover cookies or cart items from another test,
 * so tests can run in any order and in parallel.
 *
 * alwaysRun = true: the browser is started/closed even when running a single group.
 */
public abstract class BaseUiTest {

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        DriverFactory.startDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        DriverFactory.quitDriver();
    }
}
