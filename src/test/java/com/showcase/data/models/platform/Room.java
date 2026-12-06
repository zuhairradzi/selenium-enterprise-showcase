package com.showcase.data.models.platform;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/** A room on the Restful Booker Platform (POST /api/room, GET /api/room/{id}). roomid is set by the server. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Room(
        Integer roomid,
        String roomName,
        String type,
        Boolean accessible,
        Integer roomPrice,
        List<String> features,
        String description,
        String image) {}
