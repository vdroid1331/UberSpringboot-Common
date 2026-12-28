package com.example.contracts;

/** {@code estimated} means that no map was used. */
public record Route(long meters, long seconds, boolean estimated) {
}
