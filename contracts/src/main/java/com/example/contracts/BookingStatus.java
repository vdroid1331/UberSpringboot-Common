package com.example.contracts;

public enum BookingStatus {
    REQUESTED,
    DRIVER_ASSIGNED,
    CAB_ARRIVED,
    IN_RIDE,
    COMPLETED,
    CANCELLED,
    NO_DRIVER_FOUND;

    /** The only place that says which status can follow which. */
    public boolean canBecome(BookingStatus next) {
        return switch (this) {
            case REQUESTED -> next == DRIVER_ASSIGNED || next == CANCELLED || next == NO_DRIVER_FOUND;
            case DRIVER_ASSIGNED -> next == CAB_ARRIVED || next == CANCELLED;
            case CAB_ARRIVED -> next == IN_RIDE || next == CANCELLED;
            case IN_RIDE -> next == COMPLETED;
            case COMPLETED, CANCELLED, NO_DRIVER_FOUND -> false;
        };
    }

    /** The ride is not over yet. */
    public boolean isOpen() {
        return this == REQUESTED || this == DRIVER_ASSIGNED || this == CAB_ARRIVED || this == IN_RIDE;
    }
}
