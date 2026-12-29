package com.example.contracts;

/** The Aadhaar number is left out on purpose. {@code approvalNote} says why a driver was denied. */
public record DriverProfile(Long id, String name, String phoneNumber, String licenseNumber,
                            DriverApprovalStatus approvalStatus, Double rating, CarDetails car, String approvalNote, boolean suspended) {
}
