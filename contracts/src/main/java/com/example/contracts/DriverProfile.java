package com.example.contracts;

/** The Aadhaar number is left out on purpose. */
public record DriverProfile(Long id, String name, String phoneNumber, String licenseNumber,
                            DriverApprovalStatus approvalStatus, Double rating, CarDetails car) {
}
