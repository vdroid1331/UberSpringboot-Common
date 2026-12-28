package com.example.contracts;

import java.time.Instant;

public record UserRegistered(String eventId, Instant occurredAt, Long userId, App app, String name, String phoneNumber) {

    public static final String TOPIC = "user.registered";
}
