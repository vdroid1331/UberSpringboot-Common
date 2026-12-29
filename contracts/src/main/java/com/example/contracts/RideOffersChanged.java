package com.example.contracts;

import java.time.Instant;
import java.util.List;

/** Offers a ride to these drivers, or tells them that it is gone. Both use one topic, so they arrive in order. The price is what the driver's share is taken from. */
public record RideOffersChanged(EventMeta meta, Long bookingId, List<Long> driverIds, boolean open, GeoPoint pickup, GeoPoint destination, Long farePaise,
                                Instant expiresAt, Details details) implements Event {

    /** @param surgePercent 100 is the normal price */
    public record Details(ServiceType service, List<GeoPoint> stops, int surgePercent, Integer rentalHours, Instant scheduledFor, CurrencyCode currency) {

        public Details {
            currency = CurrencyCode.orFirst(currency);
        }
    }

    public static RideOffersChanged open(Long bookingId, List<Long> driverIds, GeoPoint pickup, GeoPoint destination, Long farePaise, Instant expiresAt, Details details) {
        return new RideOffersChanged(EventMeta.of(Topics.RIDE_OFFERS), bookingId, driverIds, true, pickup, destination, farePaise, expiresAt, details);
    }

    public static RideOffersChanged closed(Long bookingId, List<Long> driverIds) {
        return new RideOffersChanged(EventMeta.of(Topics.RIDE_OFFERS), bookingId, driverIds, false, null, null, null, null, null);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
