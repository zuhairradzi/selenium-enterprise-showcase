package com.showcase.data.models;

/**
 * A username/password pair. toString() masks the password, so a credential
 * printed in a log, an assertion message or a report never leaks.
 */
public record Credentials(String username, String password) {

    @Override
    public String toString() {
        return "Credentials[username=" + username + ", password=*****]";
    }
}
