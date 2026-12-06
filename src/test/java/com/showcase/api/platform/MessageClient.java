package com.showcase.api.platform;

import static com.showcase.api.platform.PlatformAuthClient.TOKEN_COOKIE;

import com.showcase.api.ApiSpecs;
import com.showcase.api.BaseApiClient;
import com.showcase.data.models.platform.MessageSummary;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import java.util.List;
import java.util.Optional;

/** /api/message - the admin inbox behind the website's contact form. */
public class MessageClient extends BaseApiClient {

    private static final String MESSAGES = "/message";
    private static final String MESSAGE_BY_ID = "/message/{id}";

    public MessageClient() {
        super(ApiSpecs.platform());
    }

    @Step("List inbox messages")
    public Response list(String token) {
        return request().cookie(TOKEN_COOKIE, token).get(MESSAGES);
    }

    @Step("Get message {id}")
    public Response get(int id, String token) {
        return request().pathParam("id", id).cookie(TOKEN_COOKIE, token).get(MESSAGE_BY_ID);
    }

    @Step("Delete message {id}")
    public Response delete(int id, String token) {
        return request().pathParam("id", id).cookie(TOKEN_COOKIE, token).delete(MESSAGE_BY_ID);
    }

    /** Finds a message by its (unique) subject. Returns a fact - the test decides if absence is a failure. */
    public Optional<MessageSummary> findBySubject(String subject, String token) {
        List<MessageSummary> inbox = list(token).as(MessageSummary.Inbox.class).messages();
        return inbox.stream()
                .filter(message -> subject.equals(message.subject()))
                .findFirst();
    }
}
