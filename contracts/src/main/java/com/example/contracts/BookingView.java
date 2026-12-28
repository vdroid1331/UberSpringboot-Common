package com.example.contracts;

public record BookingView(Long bookingId, BookingStatus bookingStatus, Long riderId, Long driverId,
                          GeoPoint startLocation, GeoPoint endLocation) {
}
