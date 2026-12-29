package com.example.contracts;

/** Staff suspended or restored a rider or driver. */
public record AccountStatusChanged(EventMeta meta, Long userId, App app, boolean suspended) implements Event {

    public static AccountStatusChanged of(Long userId, App app, boolean suspended) {
        return new AccountStatusChanged(EventMeta.of(Topics.ACCOUNT_STATUS), userId, app, suspended);
    }

    @Override
    public String key() {
        return userId.toString();
    }
}
