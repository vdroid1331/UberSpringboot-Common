package com.example.contracts;

import java.time.Instant;
import java.util.List;

/**
 * All amounts are in paise, or the smallest unit of the ride's currency.
 *
 * @param revision      grows with every change, so an app can ignore an update that is older than what it shows
 * @param startAddress  what the rider saw when they chose the place. Can be empty
 * @param startCode     only for the rider, who tells it to the driver to start the ride
 * @param paymentStatus empty while nothing has to be paid
 * @param farePaise     what the rider pays, after the discount
 * @param stops         on the way to the destination, in order
 * @param scheduledFor  when the rider wants to be picked up. Empty for now
 * @param poolId        shared by the rides that one car does together. Empty until a driver takes a pool ride
 * @param surgePercent  100 is the normal price
 * @param businessId    the company that pays
 * @param parcel        only for a parcel
 */
public record BookingView(Long bookingId, BookingStatus bookingStatus, Long riderId, Long driverId,
                          GeoPoint startLocation, GeoPoint endLocation, CarType carType, int revision,
                          Long farePaise, PaymentMethod paymentMethod, PaymentStatus paymentStatus,
                          Long cancellationFeePaise, String startCode, Instant createdAt,
                          String startAddress, String endAddress,
                          ServiceType service, List<TripStop> stops, Instant scheduledFor, int seats, Long poolId, Integer rentalHours,
                          long discountPaise, int surgePercent, Long businessId, ParcelDetails parcel, CurrencyCode currency) {

    public BookingView {
        currency = CurrencyCode.orFirst(currency);
    }
}
