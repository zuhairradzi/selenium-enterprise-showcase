package com.showcase.support;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * WHY: prices are money - compare them as BigDecimal, never as double
 * (0.1 + 0.2 != 0.3 in floating point) and never as raw strings ("$29.99").
 */
public final class Money {

    private static final Pattern AMOUNT = Pattern.compile("\\d+(?:\\.\\d+)?");

    private Money() {}

    /** "$29.99" -> 29.99, "Item total: $39.98" -> 39.98 */
    public static BigDecimal parse(String text) {
        Matcher matcher = AMOUNT.matcher(text.replace(",", ""));
        if (!matcher.find()) {
            throw new IllegalArgumentException("No amount found in '" + text + "'");
        }
        return new BigDecimal(matcher.group());
    }
}
