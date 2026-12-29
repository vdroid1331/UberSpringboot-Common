package com.example.contracts;

import java.util.List;

/** A ride needs a driver. {@code carType} is empty when any car will do. */
public record RideRequested(EventMeta meta, Long bookingId, int attempt, GeoPoint pickup, double radiusKm, CarType carType, ServiceType service, List<Long> excludedDriverIds) implements Event {

    public static RideRequested of(Long bookingId, int attempt, GeoPoint pickup, double radiusKm, CarType carType, ServiceType service, List<Long> excludedDriverIds) {
        return new RideRequested(EventMeta.of(Topics.RIDE_REQUESTED), bookingId, attempt, pickup, radiusKm, carType, service, excludedDriverIds);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
