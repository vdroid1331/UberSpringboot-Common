package com.example.contracts;

/** Switches that staff can change while everything is running. The default counts until someone does. */
public enum Flag {
    BOOKINGS(true, "Riders can book rides"),
    CASH(true, "Riders can choose to pay in cash"),
    DRIVER_SIGNUP(true, "New drivers can sign up"),
    SURGE(true, "Rides cost more where many riders wait for few cars"),
    POOLING(true, "Riders can share a car with others"),
    REFUND_BY_TWO_PEOPLE(false, "A refund is approved by someone other than the person who asked for it");

    private final boolean byDefault;
    private final String description;

    Flag(boolean byDefault, String description) {
        this.byDefault = byDefault;
        this.description = description;
    }

    public boolean byDefault() {
        return byDefault;
    }

    public String description() {
        return description;
    }
}
