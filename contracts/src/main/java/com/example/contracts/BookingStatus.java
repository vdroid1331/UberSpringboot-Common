package com.example.contracts;

public enum BookingStatus {
    REQUESTED,
    DRIVER_ASSIGNED,
    CAB_ARRIVED,
    IN_RIDE,
    COMPLETED,
    CANCELLED,
    NO_DRIVER_FOUND;

    /** The ride is not over yet. */
    public boolean isOpen() {
        return this == REQUESTED || this == DRIVER_ASSIGNED || this == CAB_ARRIVED || this == IN_RIDE;
    }
}
