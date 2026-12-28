package com.example.contracts;

import java.time.Instant;
import java.util.UUID;

/**
 * @param type    also the topic
 * @param version raised when a change would break existing consumers
 */
public record EventMeta(String eventId, String type, int version, Instant occurredAt) {

    public static EventMeta of(String type) {
        return of(type, UUID.randomUUID().toString());
    }

    /** For an event that may be produced twice from the same cause. Consumers then recognise the repeat. */
    public static EventMeta of(String type, String eventId) {
        return new EventMeta(eventId, type, 1, Instant.now());
    }
}
