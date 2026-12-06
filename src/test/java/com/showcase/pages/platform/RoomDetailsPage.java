package com.showcase.pages.platform;

import com.showcase.config.Config;
import com.showcase.pages.BasePage;
import java.util.List;
import org.openqa.selenium.By;

/**
 * The public page a guest sees for one room: /reservation/{roomId}.
 *
 * WHY THIS PAGE (and not the admin screen) for verification: it is what a GUEST
 * sees. "Admin created a room through the API -> guests can see it" is the real
 * business promise, and it needs no admin UI login.
 */
public class RoomDetailsPage extends BasePage {

    private static final By TITLE = By.tagName("h1");
    private static final By DESCRIPTION = By.xpath("//h2[normalize-space()='Room Description']/following-sibling::p");
    private static final By FEATURES = By.xpath("//h2[normalize-space()='Room Features']/following-sibling::div//span");

    // No wait in the constructor: created before we navigate (same pattern as LoginPage).

    public RoomDetailsPage open(int roomId) {
        openUrl(Config.platformBaseUrl() + "/reservation/" + roomId);
        // The room is fetched by the browser after the page loads: wait for its data, not just the shell.
        waits.visible(DESCRIPTION);
        return this;
    }

    /** e.g. "Suite Room" - the page shows the room TYPE as its title. */
    public String title() {
        return getText(TITLE);
    }

    public String description() {
        return getText(DESCRIPTION);
    }

    public List<String> features() {
        return getTexts(FEATURES);
    }
}
