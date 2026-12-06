package com.showcase.config;

import java.time.Duration;
import java.util.Optional;

/**
 * WHY THIS EXISTS: typed, named accessors. Code says Config.explicitTimeout(),
 * not ConfigLoader.getInt("timeout.explicit") - so a typo in a key is a compile
 * error in one place instead of a runtime surprise in fifty tests.
 */
public final class Config {

    private Config() {}

    // ----- Systems under test -----
    public static String uiBaseUrl() {
        return ConfigLoader.get("ui.base.url");
    }

    public static String apiBaseUrl() {
        return ConfigLoader.get("api.base.url");
    }

    public static String platformBaseUrl() {
        return ConfigLoader.get("platform.base.url");
    }

    public static String platformApiBaseUrl() {
        return ConfigLoader.get("platform.api.base.url");
    }

    // ----- Browser -----
    public static String browser() {
        return ConfigLoader.get("browser");
    }

    /** CI runners have no screen, so CI=true (set by GitHub Actions) always forces headless. */
    public static boolean headless() {
        return ConfigLoader.getBoolean("headless") || "true".equalsIgnoreCase(System.getenv("CI"));
    }

    /** Empty means "run a local browser". */
    public static Optional<String> gridUrl() {
        return ConfigLoader.find("grid.url");
    }

    public static int windowWidth() {
        return ConfigLoader.getInt("window.width");
    }

    public static int windowHeight() {
        return ConfigLoader.getInt("window.height");
    }

    // ----- Timeouts -----
    public static Duration explicitTimeout() {
        return Duration.ofSeconds(ConfigLoader.getInt("timeout.explicit"));
    }

    public static Duration pageLoadTimeout() {
        return Duration.ofSeconds(ConfigLoader.getInt("timeout.page.load"));
    }

    public static Duration apiTimeout() {
        return Duration.ofSeconds(ConfigLoader.getInt("timeout.api"));
    }

    // ----- Execution -----
    public static int retryMax() {
        return ConfigLoader.getInt("retry.max");
    }

    public static boolean logApiAsCurl() {
        return ConfigLoader.getBoolean("api.log.curl");
    }
}
