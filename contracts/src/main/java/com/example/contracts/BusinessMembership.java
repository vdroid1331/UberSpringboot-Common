package com.example.contracts;

/**
 * Whose account a rider can use.
 *
 * @param monthlyLimitPaise what this rider may spend in a month. Empty without a limit
 * @param currency          the company pays only for rides in this one
 */
public record BusinessMembership(Long businessId, String name, boolean active, Long monthlyLimitPaise, CurrencyCode currency) {

    public BusinessMembership {
        currency = CurrencyCode.orFirst(currency);
    }
}
