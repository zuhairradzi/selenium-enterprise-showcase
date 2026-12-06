package com.showcase.api.platform;

import com.showcase.api.ApiSpecs;
import com.showcase.api.BaseApiClient;
import com.showcase.data.models.Credentials;
import io.qameta.allure.Step;
import io.restassured.response.Response;

/**
 * POST /api/auth/login. The platform returns the admin token as a "token"
 * COOKIE (the body is empty), and tokens expire after a few minutes - so ask
 * for a fresh one per test instead of caching one for the whole run.
 */
public class PlatformAuthClient extends BaseApiClient {

    public static final String TOKEN_COOKIE = "token";

    public PlatformAuthClient() {
        super(ApiSpecs.platform());
    }

    @Step("Log in to the platform API as {credentials.username}")
    public Response login(Credentials credentials) {
        return request().body(credentials).post("/auth/login");
    }

    /** Setup helper: fails fast with a clear message if the admin login is broken. */
    public String adminToken(Credentials credentials) {
        Response response = login(credentials);
        String token = response.getCookie(TOKEN_COOKIE);
        if (response.statusCode() != 200 || token == null) {
            throw new IllegalStateException("Platform login failed with status " + response.statusCode()
                    + ". Check PLATFORM_ADMIN_USERNAME / PLATFORM_ADMIN_PASSWORD in .env");
        }
        return token;
    }
}
