package com.showcase.api.platform;

import static com.showcase.api.platform.PlatformAuthClient.TOKEN_COOKIE;

import com.showcase.api.ApiSpecs;
import com.showcase.api.BaseApiClient;
import com.showcase.data.models.platform.Room;
import io.qameta.allure.Step;
import io.restassured.response.Response;

/** /api/room - creating and deleting rooms needs the admin token; reading is public. */
public class RoomClient extends BaseApiClient {

    private static final String ROOMS = "/room";
    private static final String ROOM_BY_ID = "/room/{id}";

    public RoomClient() {
        super(ApiSpecs.platform());
    }

    @Step("Create room '{room.roomName}' ({room.type})")
    public Response create(Room room, String token) {
        return request().cookie(TOKEN_COOKIE, token).body(room).post(ROOMS);
    }

    @Step("Get room {id}")
    public Response get(int id) {
        return request().pathParam("id", id).get(ROOM_BY_ID);
    }

    @Step("Delete room {id}")
    public Response delete(int id, String token) {
        return request().pathParam("id", id).cookie(TOKEN_COOKIE, token).delete(ROOM_BY_ID);
    }
}
