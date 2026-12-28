package com.example.websupport;

/** Paths a service opens to callers without a token. Everything else needs one. */
public record PublicPaths(String... patterns) {
}
