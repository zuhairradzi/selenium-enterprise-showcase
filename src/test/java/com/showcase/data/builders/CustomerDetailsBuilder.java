package com.showcase.data.builders;

import com.showcase.data.models.CustomerDetails;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * WHY BUILDERS: a test states only what MATTERS to it.
 *   aCustomer().build()                  -> "any valid customer"
 *   aCustomer().withoutPostalCode().build() -> "valid, except the postal code"
 * Defaults are valid and unique per call, so parallel tests never collide.
 */
public final class CustomerDetailsBuilder {

    private String firstName = "Test";
    private String lastName = "Customer-" + UUID.randomUUID().toString().substring(0, 8);
    private String postalCode = String.valueOf(ThreadLocalRandom.current().nextInt(10000, 99999));

    private CustomerDetailsBuilder() {}

    public static CustomerDetailsBuilder aCustomer() {
        return new CustomerDetailsBuilder();
    }

    public CustomerDetailsBuilder withFirstName(String firstName) {
        this.firstName = firstName;
        return this;
    }

    public CustomerDetailsBuilder withLastName(String lastName) {
        this.lastName = lastName;
        return this;
    }

    public CustomerDetailsBuilder withPostalCode(String postalCode) {
        this.postalCode = postalCode;
        return this;
    }

    public CustomerDetailsBuilder withoutPostalCode() {
        return withPostalCode("");
    }

    public CustomerDetails build() {
        return new CustomerDetails(firstName, lastName, postalCode);
    }
}
