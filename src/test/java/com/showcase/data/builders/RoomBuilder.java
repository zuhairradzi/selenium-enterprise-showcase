package com.showcase.data.builders;

import com.showcase.data.models.platform.Room;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Valid, unique rooms. The UNIQUE description is what lets a test find "its"
 * room on a shared public site where other people create rooms too.
 */
public final class RoomBuilder {

    private static final List<String> TYPES = List.of("Single", "Double", "Twin", "Family", "Suite");

    private final String runId = UUID.randomUUID().toString().substring(0, 8);
    private String roomName = "HT" + ThreadLocalRandom.current().nextInt(100, 999);
    private String type = TYPES.get(ThreadLocalRandom.current().nextInt(TYPES.size()));
    private boolean accessible = true;
    private int roomPrice = ThreadLocalRandom.current().nextInt(50, 400);
    private List<String> features = List.of("WiFi", "TV");
    private String description = "Hybrid test room " + runId + " - created through the API, checked in the UI.";

    private RoomBuilder() {}

    public static RoomBuilder aRoom() {
        return new RoomBuilder();
    }

    public RoomBuilder withType(String type) {
        this.type = type;
        return this;
    }

    public RoomBuilder withPrice(int roomPrice) {
        this.roomPrice = roomPrice;
        return this;
    }

    public RoomBuilder withFeatures(String... features) {
        this.features = List.of(features);
        return this;
    }

    public RoomBuilder notAccessible() {
        this.accessible = false;
        return this;
    }

    public Room build() {
        return new Room(null, roomName, type, accessible, roomPrice, features, description, "/images/room2.jpg");
    }
}
