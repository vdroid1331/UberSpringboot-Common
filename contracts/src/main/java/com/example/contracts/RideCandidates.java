package com.example.contracts;

import java.util.List;

/** Drivers who could take the ride. Those in a queue come in its order. May be empty. */
public record RideCandidates(EventMeta meta, Long bookingId, int attempt, List<Candidate> drivers) implements Event {

    /** The same attempt always gets the same event ID. */
    public static RideCandidates of(Long bookingId, int attempt, List<Candidate> drivers) {
        return new RideCandidates(EventMeta.of(Topics.RIDE_CANDIDATES, "candidates-" + bookingId + "-" + attempt), bookingId, attempt, drivers);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
