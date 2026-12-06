package com.showcase.data;

/**
 * The saucedemo catalogue as reference data. Tests say SauceProduct.BACKPACK,
 * not "Sauce Labs Backpack" - a renamed product is fixed here, once.
 */
public enum SauceProduct {
    BACKPACK("Sauce Labs Backpack"),
    BIKE_LIGHT("Sauce Labs Bike Light"),
    BOLT_T_SHIRT("Sauce Labs Bolt T-Shirt"),
    FLEECE_JACKET("Sauce Labs Fleece Jacket"),
    ONESIE("Sauce Labs Onesie"),
    RED_T_SHIRT("Test.allTheThings() T-Shirt (Red)");

    private final String displayName;

    SauceProduct(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    /** "Sauce Labs Backpack" -> BACKPACK. Lets feature files use the names a shopper sees. */
    public static SauceProduct fromDisplayName(String name) {
        for (SauceProduct product : values()) {
            if (product.displayName.equals(name.trim())) {
                return product;
            }
        }
        throw new IllegalArgumentException("Unknown product '" + name + "'. Known: "
                + java.util.Arrays.stream(values())
                        .map(SauceProduct::displayName)
                        .toList());
    }
}
