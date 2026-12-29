package com.example.contracts;

import java.util.Map;

/**
 * Something a member of staff did. Saved in the audit log.
 *
 * @param action  for example {@code driver.approval}
 * @param target  what it was done to, for example {@code driver:12}
 * @param changes the values before and after, by name
 * @param note    the reason the person gave
 */
public record AdminAction(EventMeta meta, Long actorId, String action, String target, Map<String, Change> changes, String note) implements Event {

    public record Change(Object before, Object after) {
    }

    public static AdminAction of(Long actorId, String action, String target, Map<String, Change> changes, String note) {
        return new AdminAction(EventMeta.of(Topics.ADMIN_ACTION), actorId, action, target, changes, note);
    }

    @Override
    public String key() {
        return target;
    }
}
