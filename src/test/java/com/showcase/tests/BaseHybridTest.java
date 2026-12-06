package com.showcase.tests;

import com.showcase.api.platform.MessageClient;
import com.showcase.api.platform.PlatformAuthClient;
import com.showcase.api.platform.RoomClient;
import com.showcase.data.TestUsers;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;

/**
 * WHY HYBRID TESTS: use each interface for what it is good at.
 *
 *   Pure UI test of "a new room is visible to guests":
 *     log in to admin UI -> fill 7 fields -> save -> log out -> open the room page.
 *     ~40 UI actions, each one a chance for a timing flake, 20-30 seconds.
 *   Hybrid test:
 *     ONE API call creates the room (~0.3 s, no rendering, no waits)
 *     -> the UI is used only for the thing under test: what the guest sees.
 *
 * Faster, because HTTP calls skip rendering. Less flaky, because there are fewer
 * browser steps that can time out. More precise, because a failure points at the
 * part being tested, not at a broken admin form three screens earlier.
 *
 * The same idea in reverse: a guest action happens in the UI, and the API is the
 * fast, exact way to check what the system actually stored.
 *
 * CLEAN-UP through the API too: every room or message a test creates is deleted
 * in @AfterMethod, even when the test fails, so the shared demo site stays clean.
 */
public abstract class BaseHybridTest extends BaseUiTest {

    private static final Logger log = LoggerFactory.getLogger(BaseHybridTest.class);

    protected final PlatformAuthClient platformAuth = new PlatformAuthClient();
    protected final RoomClient rooms = new RoomClient();
    protected final MessageClient messages = new MessageClient();

    // ThreadLocal: one test-class instance is shared by parallel test methods.
    private final ThreadLocal<List<Integer>> roomsToDelete = ThreadLocal.withInitial(ArrayList::new);
    private final ThreadLocal<List<String>> messageSubjectsToDelete = ThreadLocal.withInitial(ArrayList::new);

    /** A fresh admin token: platform tokens expire after a few minutes. */
    protected String adminToken() {
        return platformAuth.adminToken(TestUsers.platformAdmin());
    }

    protected void deleteRoomAfterTest(int roomId) {
        roomsToDelete.get().add(roomId);
    }

    /** Messages created through the UI have no id yet - remember the unique subject instead. */
    protected void deleteMessageAfterTest(String subject) {
        messageSubjectsToDelete.get().add(subject);
    }

    @AfterMethod(alwaysRun = true)
    public void deleteTestData() {
        try {
            if (roomsToDelete.get().isEmpty() && messageSubjectsToDelete.get().isEmpty()) {
                return;
            }
            String token = adminToken();
            roomsToDelete
                    .get()
                    .forEach(id -> log.info(
                            "Clean-up: delete room {} -> {}",
                            id,
                            rooms.delete(id, token).statusCode()));
            messageSubjectsToDelete
                    .get()
                    .forEach(subject -> messages.findBySubject(subject, token)
                            .ifPresent(m -> log.info(
                                    "Clean-up: delete message {} -> {}",
                                    m.id(),
                                    messages.delete(m.id(), token).statusCode())));
        } finally {
            roomsToDelete.remove();
            messageSubjectsToDelete.remove();
        }
    }
}
