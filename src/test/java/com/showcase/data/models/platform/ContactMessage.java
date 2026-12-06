package com.showcase.data.models.platform;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * A guest's contact message: what the UI form sends and what GET /api/message/{id}
 * returns. messageid is set by the server, so it is null in what we send.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ContactMessage(
        Integer messageid, String name, String email, String phone, String subject, String description) {

    /** The same message without the server-assigned id - for comparing "what we sent" with "what was stored". */
    public ContactMessage withoutId() {
        return new ContactMessage(null, name, email, phone, subject, description);
    }
}
