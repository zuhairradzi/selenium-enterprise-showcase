package com.showcase.tests.hybrid;

import static com.showcase.data.builders.ContactMessageBuilder.aContactMessage;
import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.data.models.platform.ContactMessage;
import com.showcase.data.models.platform.MessageSummary;
import com.showcase.pages.platform.PlatformHomePage;
import com.showcase.reporting.Epics;
import com.showcase.tests.BaseHybridTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Epic(Epics.HOTEL_PLATFORM)
@Feature("Guest contact")
public class ContactMessageHybridTest extends BaseHybridTest {

    @Story("Contact form")
    @Severity(SeverityLevel.NORMAL)
    @Test(
            groups = {"hybrid", "regression"},
            description = "A message sent through the UI is stored exactly as typed")
    public void contactMessageSentInUiIsStoredByTheSystem() {
        ContactMessage sent = aContactMessage().build();
        deleteMessageAfterTest(sent.subject()); // registered first: clean-up runs even if the UI part fails

        // ACT in the UI: the guest's real journey.
        PlatformHomePage home = new PlatformHomePage().open().sendContactMessage(sent);
        assertThat(home.confirmationMessage()).contains("Thanks for getting in touch", sent.name());

        // ASSERT through the API: exact, field by field - no clicking through the admin inbox.
        String token = adminToken();
        MessageSummary inboxRow = messages.findBySubject(sent.subject(), token)
                .orElseThrow(() -> new AssertionError("Message '" + sent.subject() + "' is not in the admin inbox"));
        assertThat(inboxRow.read()).as("a new message is unread").isFalse();

        ContactMessage stored = messages.get(inboxRow.id(), token)
                .then()
                .statusCode(200)
                .extract()
                .as(ContactMessage.class);
        assertThat(stored.withoutId()).isEqualTo(sent);
    }
}
