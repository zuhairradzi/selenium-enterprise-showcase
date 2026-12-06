package com.showcase.reporting;

/**
 * WHY: Allure groups the "Behaviors" tab by Epic > Feature > Story. TestNG tests
 * (@Epic) and Cucumber features (@epic= tag) must use the SAME names, or one
 * product area shows up twice. One constant per epic keeps them aligned.
 * No spaces: Cucumber tags cannot contain them.
 */
public final class Epics {

    public static final String ONLINE_SHOP = "Online-shop";
    public static final String BOOKING_API = "Booking-API";
    public static final String HOTEL_PLATFORM = "Hotel-platform";
    public static final String FRAMEWORK = "Framework-self-tests";

    private Epics() {}
}
