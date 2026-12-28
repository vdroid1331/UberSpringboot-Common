package com.example.contracts;

import java.time.Instant;

/**
 * A driver moved during a ride.
 *
 * @param arrivesAt when they reach the pickup, or the destination once the ride has started
 */
public record DriverLocationChanged(EventMeta meta, Long driverId, Long bookingId, Long riderId, GeoPoint position, Instant arrivesAt) implements Event {

    public static DriverLocationChanged of(Long driverId, Long bookingId, Long riderId, GeoPoint position, Instant arrivesAt) {
        return new DriverLocationChanged(EventMeta.of(Topics.DRIVER_LOCATION), driverId, bookingId, riderId, position, arrivesAt);
    }

    @Override
    public String key() {
        return driverId.toString();
    }
}
