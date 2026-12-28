package com.example.contracts;

import java.util.List;

/** Drivers who could take the ride, nearest first. May be empty. */
public record RideCandidates(EventMeta meta, Long bookingId, int attempt, List<Long> driverIds) implements Event {

    /** The same attempt always gets the same event ID. */
    public static RideCandidates of(Long bookingId, int attempt, List<Long> driverIds) {
        return new RideCandidates(EventMeta.of(Topics.RIDE_CANDIDATES, "candidates-" + bookingId + "-" + attempt), bookingId, attempt, driverIds);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
