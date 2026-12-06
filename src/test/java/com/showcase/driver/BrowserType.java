package com.showcase.driver;

import java.util.Arrays;
import java.util.Locale;

/** WHY: an enum turns a typo like "chorme" into a clear error at start-up, not a null later. */
public enum BrowserType {
    CHROME,
    FIREFOX,
    EDGE;

    public static BrowserType from(String name) {
        try {
            return valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Unsupported browser '" + name + "'. Use one of "
                            + Arrays.toString(values()).toLowerCase(Locale.ROOT),
                    e);
        }
    }
}
