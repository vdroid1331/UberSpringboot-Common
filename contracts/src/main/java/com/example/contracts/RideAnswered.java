package com.example.contracts;

/** A driver answered an offer. The topic says what the answer was. */
public record RideAnswered(EventMeta meta, Long bookingId, Long driverId) implements Event {

    public static RideAnswered of(boolean accepted, Long bookingId, Long driverId) {
        return new RideAnswered(EventMeta.of(accepted ? Topics.RIDE_ACCEPTED : Topics.RIDE_DECLINED), bookingId, driverId);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
