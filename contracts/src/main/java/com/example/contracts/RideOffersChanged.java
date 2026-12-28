package com.example.contracts;

import java.time.Instant;
import java.util.List;

/** Offers a ride to these drivers, or tells them that it is gone. Both use one topic, so they arrive in order. */
public record RideOffersChanged(EventMeta meta, Long bookingId, List<Long> driverIds, boolean open, GeoPoint pickup, GeoPoint destination, Long farePaise,
                                Instant expiresAt) implements Event {

    public static RideOffersChanged open(Long bookingId, List<Long> driverIds, GeoPoint pickup, GeoPoint destination, Long farePaise, Instant expiresAt) {
        return new RideOffersChanged(EventMeta.of(Topics.RIDE_OFFERS), bookingId, driverIds, true, pickup, destination, farePaise, expiresAt);
    }

    public static RideOffersChanged closed(Long bookingId, List<Long> driverIds) {
        return new RideOffersChanged(EventMeta.of(Topics.RIDE_OFFERS), bookingId, driverIds, false, null, null, null, null);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
