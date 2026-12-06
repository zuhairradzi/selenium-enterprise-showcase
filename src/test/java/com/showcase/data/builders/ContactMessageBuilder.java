package com.showcase.data.builders;

import com.showcase.data.models.platform.ContactMessage;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Valid contact messages that pass the platform's validation rules
 * (phone 11-21 chars, subject 5-100, message 20-2000). The unique subject is
 * how the test finds its own message in the shared admin inbox.
 */
public final class ContactMessageBuilder {

    private final String runId = UUID.randomUUID().toString().substring(0, 8);
    private String name = "Hybrid Tester";
    private String email = "hybrid." + runId + "@example.com";
    private String phone = "0" + ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L);
    private String subject = "Hybrid check " + runId;
    private String description = "Automated hybrid test " + runId + ": sent through the UI, verified through the API.";

    private ContactMessageBuilder() {}

    public static ContactMessageBuilder aContactMessage() {
        return new ContactMessageBuilder();
    }

    public ContactMessageBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public ContactMessageBuilder withSubject(String subject) {
        this.subject = subject;
        return this;
    }

    public ContactMessage build() {
        return new ContactMessage(null, name, email, phone, subject, description);
    }
}
