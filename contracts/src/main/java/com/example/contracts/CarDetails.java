package com.example.contracts;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CarDetails(@NotBlank String plateNumber, @NotBlank String brand, @NotBlank String model,
                         @NotNull CarType carType, @NotBlank String color) {
}
