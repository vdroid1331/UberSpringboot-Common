package com.example.contracts;

import jakarta.validation.constraints.NotNull;

public record DriverApprovalRequest(@NotNull DriverApprovalStatus status) {
}
