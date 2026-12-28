package com.example.contracts;

/** A driver moved during a ride. */
public record DriverLocationChanged(EventMeta meta, Long driverId, Long bookingId, Long riderId, GeoPoint position) implements Event {

    public static DriverLocationChanged of(Long driverId, Long bookingId, Long riderId, GeoPoint position) {
        return new DriverLocationChanged(EventMeta.of(Topics.DRIVER_LOCATION), driverId, bookingId, riderId, position);
    }

    @Override
    public String key() {
        return driverId.toString();
    }
}
