package com.showcase.data;

import com.showcase.config.ConfigLoader;
import com.showcase.data.models.Credentials;
import java.util.UUID;

/**
 * WHY: tests ask for "the standard user", never for a username and password.
 * Values come from environment variables / .env via ConfigLoader.secret().
 */
public final class TestUsers {

    private TestUsers() {}

    public static Credentials sauceStandardUser() {
        return new Credentials(ConfigLoader.secret("SAUCE_USERNAME"), ConfigLoader.secret("SAUCE_PASSWORD"));
    }

    public static Credentials bookerAdmin() {
        return new Credentials(ConfigLoader.secret("BOOKER_USERNAME"), ConfigLoader.secret("BOOKER_PASSWORD"));
    }

    public static Credentials platformAdmin() {
        return new Credentials(
                ConfigLoader.secret("PLATFORM_ADMIN_USERNAME"), ConfigLoader.secret("PLATFORM_ADMIN_PASSWORD"));
    }

    /** Generated per call, so it can never match a real account. */
    public static Credentials unknownUser() {
        return new Credentials("unknown-" + UUID.randomUUID(), UUID.randomUUID().toString());
    }

    /**
     * A login attempt described by KIND of value - "standard", "unknown" or "blank" - so
     * feature files and CSV files never contain a real username or password.
     */
    public static Credentials loginAttempt(String usernameKind, String passwordKind) {
        Credentials standard = sauceStandardUser();
        Credentials unknown = unknownUser();
        return new Credentials(
                pick(usernameKind, standard.username(), unknown.username()),
                pick(passwordKind, standard.password(), unknown.password()));
    }

    private static String pick(String kind, String standardValue, String unknownValue) {
        return switch (kind) {
            case "standard" -> standardValue;
            case "unknown" -> unknownValue;
            case "blank" -> "";
            default -> throw new IllegalArgumentException("Use standard, unknown or blank - not '" + kind + "'");
        };
    }
}
