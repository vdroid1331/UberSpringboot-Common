package com.example.contracts;

/**
 * @param driverId         empty until a driver is assigned
 * @param previousDriverId only when staff took the ride away from a driver to look for another one
 */
public record RideStatusChanged(EventMeta meta, Long bookingId, Long riderId, Long driverId, BookingStatus status, int revision,
                                GeoPoint pickup, GeoPoint destination, Long previousDriverId) implements Event {

    public static RideStatusChanged of(Long bookingId, Long riderId, Long driverId, BookingStatus status, int revision,
                                       GeoPoint pickup, GeoPoint destination, Long previousDriverId) {
        return new RideStatusChanged(EventMeta.of(Topics.RIDE_STATUS), bookingId, riderId, driverId, status, revision, pickup, destination, previousDriverId);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
