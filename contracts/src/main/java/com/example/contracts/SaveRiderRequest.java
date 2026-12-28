package com.example.contracts;

import jakarta.validation.constraints.NotBlank;

public record SaveRiderRequest(@NotBlank String name, @NotBlank String phoneNumber) {
}
