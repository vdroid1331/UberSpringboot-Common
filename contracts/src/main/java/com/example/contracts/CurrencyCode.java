package com.example.contracts;

import java.time.ZoneId;

/**
 * The money of a city. Amounts are whole numbers of its smallest unit, of which all of these have 100: paise, fils or pence.
 * The names of fields say "paise" for all of them. Amounts of two currencies are never added up or converted.
 */
public enum CurrencyCode {
    INR(100, "Asia/Kolkata"),
    AED(25, "Asia/Dubai"),
    GBP(10, "Europe/London");

    private final long step;
    private final ZoneId zone;

    CurrencyCode(long step, String zone) {
        this.step = step;
        this.zone = ZoneId.of(zone);
    }

    /** To an amount that people really pay, for example whole rupees. */
    public long roundUp(long paise) {
        return Math.ceilDiv(paise, step) * step;
    }

    public long roundDown(long paise) {
        return Math.floorDiv(paise, step) * step;
    }

    /** Where a day begins for the people who earn this. */
    public ZoneId zone() {
        return zone;
    }

    /** For events and answers from before there were several currencies. */
    static CurrencyCode orFirst(CurrencyCode currency) {
        return currency == null ? INR : currency;
    }
}
