package com.example.contracts;

/** A driver moved. */
public record DriverPosition(EventMeta meta, Long driverId, GeoPoint position) implements Event {

    public static DriverPosition of(Long driverId, GeoPoint position) {
        return new DriverPosition(EventMeta.of(Topics.DRIVER_POSITION), driverId, position);
    }

    @Override
    public String key() {
        return driverId.toString();
    }
}
