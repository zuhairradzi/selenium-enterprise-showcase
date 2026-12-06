package com.showcase.api.booker;

import com.showcase.api.ApiSpecs;
import com.showcase.api.BaseApiClient;
import com.showcase.data.models.Credentials;
import com.showcase.data.models.booker.TokenResponse;
import io.qameta.allure.Step;
import io.restassured.response.Response;

/**
 * POST /auth -> a token for update and delete calls.
 * The token travels as a cookie ("token=..."), as the restful-booker docs describe.
 */
public class AuthClient extends BaseApiClient {

    public AuthClient() {
        super(ApiSpecs.restfulBooker());
    }

    /** Raw call - for tests ABOUT authentication (e.g. bad credentials). */
    @Step("Request a token for user {credentials.username}")
    public Response createToken(Credentials credentials) {
        return request().body(credentials).post("/auth");
    }

    /**
     * Setup helper for tests that just NEED a token. Fails fast with a clear
     * message if auth is broken, instead of a confusing 403 three calls later.
     */
    public String tokenFor(Credentials credentials) {
        TokenResponse response = createToken(credentials).as(TokenResponse.class);
        if (response.token() == null) {
            throw new IllegalStateException("Could not get a token: " + response.reason()
                    + ". Check BOOKER_USERNAME / BOOKER_PASSWORD in .env");
        }
        return response.token();
    }
}
