package com.showcase.data.models;

/** What the checkout form asks for. Built by CustomerDetailsBuilder, never typed inline in a test. */
public record CustomerDetails(String firstName, String lastName, String postalCode) {}
