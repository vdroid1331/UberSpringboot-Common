package com.example.contracts;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record DriverLocation(
        @NotNull Long driverId,
        @NotNull @DecimalMin("-85.05112878") @DecimalMax("85.05112878") Double latitude,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude) {
}
