package com.example.contracts;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Sent to nearby drivers. */
public record RideOffer(@NotNull Long bookingId, @NotNull Long riderId, @NotEmpty List<Long> driverIds) {
}
