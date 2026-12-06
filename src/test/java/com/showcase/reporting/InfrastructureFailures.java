package com.showcase.reporting;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.regex.Pattern;

/**
 * Decides "is this failure the infrastructure's fault?" - network down, browser did not
 * start, Grid unavailable, 502/503/504 from a server we do not own.
 *
 * WHY ONE RULE, READ FROM categories.json: the Allure category "Infrastructure problems"
 * and the retry policy (InfrastructureRetry) must agree. If the report says "product
 * defect", the test must NOT have been retried - and vice versa. One pattern, one file.
 */
public final class InfrastructureFailures {

    static final String CATEGORY_NAME = "Infrastructure problems";
    private static final Pattern PATTERN = loadPattern();

    private InfrastructureFailures() {}

    /**
     * Same test Allure applies (message matches the pattern), plus the exception class names
     * of the whole cause chain: the real reason is often wrapped, e.g. a ConnectException
     * inside a WebDriverException.
     */
    public static boolean isInfrastructure(Throwable failure) {
        for (Throwable t = failure; t != null; t = t.getCause() == t ? null : t.getCause()) {
            String text = t.getClass().getName() + ": " + t.getMessage();
            if (PATTERN.matcher(text).find()) {
                return true;
            }
        }
        return false;
    }

    private static Pattern loadPattern() {
        try (InputStream in = InfrastructureFailures.class.getResourceAsStream("/allure/categories.json")) {
            if (in == null) {
                throw new IllegalStateException("allure/categories.json not found on the test classpath");
            }
            for (JsonNode category : new ObjectMapper().readTree(in)) {
                if (CATEGORY_NAME.equals(category.path("name").asText())) {
                    return Pattern.compile(category.path("messageRegex").asText());
                }
            }
            throw new IllegalStateException("categories.json has no '" + CATEGORY_NAME + "' category");
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read allure/categories.json", e);
        }
    }
}
