package com.showcase.components;

import com.showcase.pages.BasePage;
import com.showcase.pages.saucedemo.CartPage;
import com.showcase.pages.saucedemo.LoginPage;
import org.openqa.selenium.By;

/**
 * WHY A COMPONENT: the header (cart badge + burger menu) appears on EVERY page
 * after login. Kickstart code copies its locators into each test; here it is
 * written once and every page offers it via header(). If the menu changes, one
 * file changes.
 *
 * It extends BasePage only to reuse the safe, logged actions - it is a small
 * piece of a page, not a page.
 */
public class HeaderComponent extends BasePage {

    private static final By CART_LINK = By.cssSelector("[data-test='shopping-cart-link']");
    private static final By CART_BADGE = By.cssSelector("[data-test='shopping-cart-badge']");
    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK = By.cssSelector("[data-test='logout-sidebar-link']");
    private static final By RESET_APP_LINK = By.cssSelector("[data-test='reset-sidebar-link']");
    private static final By CLOSE_MENU_BUTTON = By.id("react-burger-cross-btn");

    /** Number on the cart badge; the badge is absent when the cart is empty. */
    public int cartItemCount() {
        return isDisplayed(CART_BADGE) ? Integer.parseInt(getText(CART_BADGE)) : 0;
    }

    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage();
    }

    public LoginPage logout() {
        click(MENU_BUTTON);
        click(LOGOUT_LINK);
        return new LoginPage().waitUntilLoaded();
    }

    /** Clears the demo app's saved state (the cart lives in browser storage), then closes the menu. */
    public HeaderComponent resetAppState() {
        click(MENU_BUTTON);
        click(RESET_APP_LINK);
        click(CLOSE_MENU_BUTTON);
        waits.invisible(CART_BADGE);
        return this;
    }
}
