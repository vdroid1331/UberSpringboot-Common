package com.example.contracts;

import java.util.Set;

/** The Aadhaar number is left out on purpose. {@code approvalNote} says why a driver was denied. {@code services} is what they want to drive. */
public record DriverProfile(Long id, String name, String phoneNumber, String licenseNumber,
                            DriverApprovalStatus approvalStatus, Double rating, CarDetails car, String approvalNote, boolean suspended,
                            Set<ServiceType> services) {
}
