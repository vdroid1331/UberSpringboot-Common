package com.example.contracts;

import java.util.Locale;

/** The three web apps. Each has its own path at the gateway and its own cookies, so signing in to one never affects another. */
public enum App {
    RIDER,
    DRIVER,
    ADMIN;

    /** Set by the gateway only. It removes any value sent from outside. */
    public static final String HEADER = "X-App";
    public static final String CLIENT_IP_HEADER = "X-Client-Ip";

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String path() {
        return "/" + id();
    }

    public String accessCookie() {
        return id() + "_access";
    }

    public String refreshCookie() {
        return id() + "_refresh";
    }

    public String csrfCookie() {
        return id() + "_csrf";
    }
}
