package com.example.contracts;

/** A ride ended and the rider has to pay. A booking has one payment, so the event ID is always the same. */
public record PaymentRequested(EventMeta meta, Long bookingId, Long riderId, Long driverId, long amountPaise, PaymentMethod method, PaymentReason reason) implements Event {

    public static PaymentRequested of(Long bookingId, Long riderId, Long driverId, long amountPaise, PaymentMethod method, PaymentReason reason) {
        return new PaymentRequested(EventMeta.of(Topics.PAYMENT_REQUESTED, "payment-" + bookingId), bookingId, riderId, driverId, amountPaise, method, reason);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
