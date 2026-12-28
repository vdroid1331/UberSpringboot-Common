package com.example.contracts;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public record SaveDriverRequest(@NotBlank String name, @NotBlank String phoneNumber, @NotBlank String licenseNumber,
                                String aadhaarNumber, @Valid CarDetails car) {
}
