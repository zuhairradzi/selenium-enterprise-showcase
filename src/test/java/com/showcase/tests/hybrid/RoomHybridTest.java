package com.showcase.tests.hybrid;

import static com.showcase.data.builders.RoomBuilder.aRoom;
import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.data.models.platform.Room;
import com.showcase.pages.platform.RoomDetailsPage;
import com.showcase.reporting.Epics;
import com.showcase.tests.BaseHybridTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Epic(Epics.HOTEL_PLATFORM)
@Feature("Rooms")
public class RoomHybridTest extends BaseHybridTest {

    @Story("New room visible to guests")
    @Severity(SeverityLevel.CRITICAL)
    @Test(
            groups = {"hybrid", "smoke"},
            description = "A room created by the admin API is shown to guests in the UI")
    public void roomCreatedThroughApiIsShownToGuests() {
        // ARRANGE through the API: one call instead of an admin login and a 7-field form.
        Room requested =
                aRoom().withType("Suite").withFeatures("WiFi", "Safe", "Views").build();
        Room created = rooms.create(requested, adminToken())
                .then()
                .statusCode(201)
                .extract()
                .as(Room.class);
        deleteRoomAfterTest(created.roomid());

        // ACT + ASSERT in the UI: the thing under test is what a guest sees.
        RoomDetailsPage roomPage = new RoomDetailsPage().open(created.roomid());

        assertThat(roomPage.title()).isEqualTo(requested.type() + " Room");
        assertThat(roomPage.description()).isEqualTo(requested.description());
        assertThat(roomPage.features()).containsExactlyInAnyOrderElementsOf(requested.features());
    }
}
