package com.example.contracts;

import java.time.Instant;

/** @param reachedAt empty until the driver was there */
public record TripStop(GeoPoint location, String address, Instant reachedAt) {
}
