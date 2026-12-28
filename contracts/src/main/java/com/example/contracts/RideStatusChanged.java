package com.example.contracts;

/** {@code driverId} is empty until a driver is assigned. */
public record RideStatusChanged(EventMeta meta, Long bookingId, Long riderId, Long driverId, BookingStatus status, int revision,
                                GeoPoint pickup, GeoPoint destination) implements Event {

    public static RideStatusChanged of(Long bookingId, Long riderId, Long driverId, BookingStatus status, int revision,
                                       GeoPoint pickup, GeoPoint destination) {
        return new RideStatusChanged(EventMeta.of(Topics.RIDE_STATUS), bookingId, riderId, driverId, status, revision, pickup, destination);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
