package com.showcase.steps.context;

import com.showcase.pages.saucedemo.CartPage;
import com.showcase.pages.saucedemo.InventoryPage;
import com.showcase.pages.saucedemo.LoginPage;

/**
 * WHY THIS EXISTS: LoginSteps logs in, CartSteps adds products - they need the
 * SAME page object. PicoContainer creates ONE UiContext per scenario and injects
 * it into every step class that asks for it in its constructor.
 *
 * New scenario = new UiContext, so nothing leaks between scenarios, and
 * parallel scenarios each have their own.
 */
public class UiContext {

    private LoginPage loginPage;
    private InventoryPage inventoryPage;
    private CartPage cartPage;

    public LoginPage loginPage() {
        return require(loginPage, "login page");
    }

    public void loginPage(LoginPage loginPage) {
        this.loginPage = loginPage;
    }

    public InventoryPage inventoryPage() {
        return require(inventoryPage, "inventory page");
    }

    public void inventoryPage(InventoryPage inventoryPage) {
        this.inventoryPage = inventoryPage;
    }

    public CartPage cartPage() {
        return require(cartPage, "cart page");
    }

    public void cartPage(CartPage cartPage) {
        this.cartPage = cartPage;
    }

    /** A step used out of order fails with a readable message, not a NullPointerException. */
    private static <T> T require(T value, String what) {
        if (value == null) {
            throw new IllegalStateException("No " + what + " yet - an earlier step should have opened it");
        }
        return value;
    }
}
