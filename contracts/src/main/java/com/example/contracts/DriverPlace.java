package com.example.contracts;

import java.time.Instant;

/** Where a driver was last seen. */
public record DriverPlace(GeoPoint position, Instant at) {
}
