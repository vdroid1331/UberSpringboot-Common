package com.example.websupport;

/** Staff see just enough to recognise a number. Seeing all of it is a separate step that goes into the audit log. */
public final class Masks {

    private Masks() {
    }

    /** Keeps the last four characters, or fewer of a short value. */
    public static String mask(String value) {
        if (value == null) {
            return null;
        }
        int shown = Math.min(4, value.length() / 2);
        return "•".repeat(value.length() - shown) + value.substring(value.length() - shown);
    }
}
