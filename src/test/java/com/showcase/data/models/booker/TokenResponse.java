package com.showcase.data.models.booker;

/**
 * Response of POST /auth. On success "token" is set; on bad credentials the API
 * still answers 200 but sets "reason" instead - so tests must check the body.
 */
public record TokenResponse(String token, String reason) {

    @Override
    public String toString() {
        return "TokenResponse[token=" + (token == null ? null : "*****") + ", reason=" + reason + "]";
    }
}
