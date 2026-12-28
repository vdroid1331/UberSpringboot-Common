package com.example.contracts;

/** A new rider or driver account. */
public record UserRegistered(EventMeta meta, Long userId, App app, String name, String phoneNumber) implements Event {

    public static UserRegistered of(Long userId, App app, String name, String phoneNumber) {
        return new UserRegistered(EventMeta.of(Topics.USER_REGISTERED), userId, app, name, phoneNumber);
    }

    @Override
    public String key() {
        return userId.toString();
    }
}
