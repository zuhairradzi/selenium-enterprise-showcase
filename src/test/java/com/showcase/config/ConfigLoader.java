package com.showcase.config;

import io.github.cdimascio.dotenv.Dotenv;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * WHY THIS EXISTS: one place decides where a setting comes from, so tests never
 * contain URLs, timeouts or passwords.
 *
 * Lookup order for a key such as "ui.base.url" (first non-blank value wins):
 *   1. -Dui.base.url=...          command line, one-off override
 *   2. UI_BASE_URL env variable   CI pipelines
 *   3. UI_BASE_URL in .env        your laptop (git-ignored)
 *   4. config/{env}.properties    committed defaults, env chosen by -Denv
 *
 * Everything is loaded once in static fields, which the JVM initialises
 * thread-safely, so parallel tests can read config without locks.
 */
public final class ConfigLoader {

    private static final Logger log = LoggerFactory.getLogger(ConfigLoader.class);

    private static final String ENV = System.getProperty("env", "dev").trim();
    private static final Properties FILE = loadPropertiesFor(ENV);
    private static final Dotenv DOTENV =
            Dotenv.configure().ignoreIfMissing().ignoreIfMalformed().load();

    private ConfigLoader() {}

    /** The active environment name, e.g. "dev" or "staging". */
    public static String environment() {
        return ENV;
    }

    /** A value that may legitimately be absent (e.g. grid.url). */
    public static Optional<String> find(String key) {
        String envVarName = toEnvVarName(key);
        return firstNonBlank(
                System.getProperty(key),
                System.getenv(envVarName),
                DOTENV.get(envVarName, null),
                FILE.getProperty(key));
    }

    /** A value the framework cannot run without. Fails with a message that says how to fix it. */
    public static String get(String key) {
        return find(key)
                .orElseThrow(() -> new IllegalStateException("Missing config key '" + key + "' for env '" + ENV
                        + "'. Add it to config/" + ENV + ".properties or pass -D" + key + "=..."));
    }

    public static int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Config key '" + key + "' must be a number but was '" + value + "'", e);
        }
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    /**
     * Secrets come ONLY from environment variables or .env - never from properties
     * files (committed) or -D flags (visible in process lists and CI logs).
     * The value is never logged.
     */
    public static String secret(String name) {
        return firstNonBlank(System.getenv(name), DOTENV.get(name, null))
                .orElseThrow(() -> new IllegalStateException(
                        "Missing secret '" + name + "'. Locally: copy .env.example to .env and fill it in. "
                                + "In CI: add it as a pipeline secret."));
    }

    /** "ui.base.url" -> "UI_BASE_URL", the usual naming for environment variables. */
    public static String toEnvVarName(String key) {
        return key.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
    }

    /** The precedence rule itself, kept public so it can be unit-tested without touching globals. */
    public static Optional<String> firstNonBlank(String... candidates) {
        for (String candidate : candidates) {
            if (candidate != null && !candidate.isBlank()) {
                return Optional.of(candidate.trim());
            }
        }
        return Optional.empty();
    }

    private static Properties loadPropertiesFor(String env) {
        String resource = "config/" + env + ".properties";
        Properties properties = new Properties();
        try (InputStream in = ConfigLoader.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("No config file '" + resource + "'. Use -Denv=dev or -Denv=staging.");
            }
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + resource, e);
        }
        log.info("Loaded configuration for env '{}' from {}", env, resource);
        return properties;
    }
}
