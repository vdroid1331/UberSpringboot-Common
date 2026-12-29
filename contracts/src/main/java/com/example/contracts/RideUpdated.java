package com.example.contracts;

/** Something else than the status changed: a stop, the destination or the price. The apps load the ride again. */
public record RideUpdated(EventMeta meta, Long bookingId, Long riderId, Long driverId, BookingStatus status, int revision) implements Event {

    public static RideUpdated of(Long bookingId, Long riderId, Long driverId, BookingStatus status, int revision) {
        return new RideUpdated(EventMeta.of(Topics.RIDE_UPDATED), bookingId, riderId, driverId, status, revision);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
