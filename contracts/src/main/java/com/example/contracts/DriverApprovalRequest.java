package com.example.contracts;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** {@code note} is shown to the driver. */
public record DriverApprovalRequest(@NotNull DriverApprovalStatus status, @Size(max = 255) String note) {
}
