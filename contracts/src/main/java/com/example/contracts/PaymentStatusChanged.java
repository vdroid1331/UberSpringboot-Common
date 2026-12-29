package com.example.contracts;

/** The amount never changes. A refund is counted separately. */
public record PaymentStatusChanged(EventMeta meta, Long bookingId, Long riderId, Long driverId, PaymentStatus status, long amountPaise, long refundedPaise,
                                   CurrencyCode currency) implements Event {

    public PaymentStatusChanged {
        currency = CurrencyCode.orFirst(currency);
    }

    public static PaymentStatusChanged of(Long bookingId, Long riderId, Long driverId, PaymentStatus status, long amountPaise, long refundedPaise, CurrencyCode currency) {
        return new PaymentStatusChanged(EventMeta.of(Topics.PAYMENT_STATUS), bookingId, riderId, driverId, status, amountPaise, refundedPaise, currency);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
