package com.example.contracts;

import java.time.Instant;

/** Lets one service call another. Issued by auth. */
public record ServiceToken(String token, Instant expiresAt) {
}
