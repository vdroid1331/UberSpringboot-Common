package com.example.contracts;

/**
 * A ride ended and the rider has to pay. A booking has one payment, so the event ID is always the same.
 *
 * @param discountPaise what the platform pays on top, so that the driver earns from the full price
 * @param businessId    who gets the invoice, if a company pays
 */
public record PaymentRequested(EventMeta meta, Long bookingId, Long riderId, Long driverId, long amountPaise, PaymentMethod method, PaymentReason reason, long discountPaise, Long businessId,
                               CurrencyCode currency) implements Event {

    public PaymentRequested {
        currency = CurrencyCode.orFirst(currency);
    }

    public static PaymentRequested of(Long bookingId, Long riderId, Long driverId, long amountPaise, PaymentMethod method, PaymentReason reason, long discountPaise, Long businessId,
                                      CurrencyCode currency) {
        return new PaymentRequested(EventMeta.of(Topics.PAYMENT_REQUESTED, "payment-" + bookingId), bookingId, riderId, driverId, amountPaise, method, reason, discountPaise, businessId, currency);
    }

    @Override
    public String key() {
        return bookingId.toString();
    }
}
