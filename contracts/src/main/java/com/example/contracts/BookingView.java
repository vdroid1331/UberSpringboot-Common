package com.example.contracts;

/** {@code revision} grows with every change, so an app can ignore an update that is older than what it shows. */
public record BookingView(Long bookingId, BookingStatus bookingStatus, Long riderId, Long driverId,
                          GeoPoint startLocation, GeoPoint endLocation, CarType carType, int revision) {
}
