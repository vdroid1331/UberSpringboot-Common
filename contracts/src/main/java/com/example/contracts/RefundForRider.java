package com.example.contracts;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** A rider asks for money back. @param amountPaise empty for everything that is left of the payment */
public record RefundForRider(@NotNull Long riderId, @Positive Long amountPaise, @NotBlank @Size(max = 255) String reason) {
}
