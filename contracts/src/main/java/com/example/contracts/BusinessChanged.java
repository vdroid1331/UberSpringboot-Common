package com.example.contracts;

import java.util.List;

/**
 * A company whose employees ride on one invoice.
 *
 * @param adminIds riders who may see its invoices
 * @param revision grows with every change
 */
public record BusinessChanged(EventMeta meta, Long businessId, String name, String gstin, String billingAddress, List<Long> adminIds, int revision, CurrencyCode currency) implements Event {

    public BusinessChanged {
        currency = CurrencyCode.orFirst(currency);
    }

    public static BusinessChanged of(Long businessId, String name, String gstin, String billingAddress, List<Long> adminIds, int revision, CurrencyCode currency) {
        return new BusinessChanged(EventMeta.of(Topics.BUSINESS_CHANGED), businessId, name, gstin, billingAddress, adminIds, revision, currency);
    }

    @Override
    public String key() {
        return businessId.toString();
    }
}
