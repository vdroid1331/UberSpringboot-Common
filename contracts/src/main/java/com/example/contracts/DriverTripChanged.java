package com.example.contracts;

import java.util.List;

/**
 * What a driver does now. Everything about one driver has the same key, so the last message is always the truth.
 *
 * @param passengers empty when the driver is free. More than one only in a pool
 * @param target     where they drive to next
 * @param metered    the distance counts for the price
 */
public record DriverTripChanged(EventMeta meta, Long driverId, List<Passenger> passengers, GeoPoint target, boolean metered) implements Event {

    /** @param next the driver is on the way to this rider, or brings them to where they want to go next */
    public record Passenger(Long bookingId, Long riderId, boolean next) {
    }

    public static DriverTripChanged of(Long driverId, List<Passenger> passengers, GeoPoint target, boolean metered) {
        return new DriverTripChanged(EventMeta.of(Topics.DRIVER_TRIP), driverId, passengers, target, metered);
    }

    public static DriverTripChanged free(Long driverId) {
        return of(driverId, List.of(), null, false);
    }

    @Override
    public String key() {
        return driverId.toString();
    }
}
