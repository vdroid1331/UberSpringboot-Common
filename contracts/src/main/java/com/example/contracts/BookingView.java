package com.example.contracts;

import java.time.Instant;

/**
 * All amounts are in paise.
 *
 * @param revision      grows with every change, so an app can ignore an update that is older than what it shows
 * @param startAddress  what the rider saw when they chose the place. Can be empty
 * @param startCode     only for the rider, who tells it to the driver to start the ride
 * @param paymentStatus empty while nothing has to be paid
 */
public record BookingView(Long bookingId, BookingStatus bookingStatus, Long riderId, Long driverId,
                          GeoPoint startLocation, GeoPoint endLocation, CarType carType, int revision,
                          Long farePaise, PaymentMethod paymentMethod, PaymentStatus paymentStatus,
                          Long cancellationFeePaise, String startCode, Instant createdAt,
                          String startAddress, String endAddress) {
}
