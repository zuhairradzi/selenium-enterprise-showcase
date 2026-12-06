package com.showcase.data.models.platform;

import java.util.List;

/** One row of GET /api/message - the admin inbox shows only these fields. */
public record MessageSummary(int id, String name, String subject, boolean read) {

    /** The list endpoint wraps the rows: {"messages": [...]}. */
    public record Inbox(List<MessageSummary> messages) {}
}
