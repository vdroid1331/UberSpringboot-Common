package com.example.contracts;

/** The rider and the driver of a ride write to each other. */
public record RideMessageSent(EventMeta meta, Long bookingId, Long riderId, Long driverId, Long messageId, App sender, String body) implements Event {

    public static RideMessageSent of(Long bookingId, Long riderId, Long driverId, Long messageId, App sender, String body) {
        return new RideMessageSent(EventMeta.of(Topics.RIDE_CHAT), bookingId, riderId, driverId, messageId, sender, body);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
