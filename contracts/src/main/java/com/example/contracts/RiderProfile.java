package com.example.contracts;

import java.time.Instant;

public record RiderProfile(Long id, String name, String phoneNumber, Double rating, Instant createdAt, boolean suspended) {
}
