package com.example.contracts;

import java.time.Instant;

/**
 * What support may know about a ride. It leaves out names, addresses, places and the start code on purpose,
 * because the support assistant passes it on to an AI provider. Amounts are in paise.
 *
 * @param fare how the fare was calculated
 */
public record RideForSupport(Long bookingId, BookingStatus status, Instant createdAt, Instant startedAt, Instant endedAt, ServiceType service, CarType carType, String city,
                             Long farePaise, Fare fare, Long cancellationFeePaise, String cancelReason, PaymentMethod paymentMethod, PaymentStatus paymentStatus,
                             long refundedPaise, CurrencyCode currency) {

    public RideForSupport {
        currency = CurrencyCode.orFirst(currency);
    }

    public record Fare(long meters, long seconds, long basePaise, long distancePaise, long timePaise, long surgePaise, long feesPaise, long extraPaise, long discountPaise,
                       long adjustmentPaise) {
    }
}
