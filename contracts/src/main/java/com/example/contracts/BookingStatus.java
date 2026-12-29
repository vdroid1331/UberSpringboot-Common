package com.example.contracts;

public enum BookingStatus {
    /** Booked for later. Nobody looks for a driver yet. */
    SCHEDULED,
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
            case SCHEDULED -> next == REQUESTED || next == CANCELLED;
            case REQUESTED -> next == DRIVER_ASSIGNED || next == CANCELLED || next == NO_DRIVER_FOUND;
            case DRIVER_ASSIGNED -> next == CAB_ARRIVED || next == CANCELLED;
            case CAB_ARRIVED -> next == IN_RIDE || next == CANCELLED;
            case IN_RIDE -> next == COMPLETED;
            case COMPLETED, CANCELLED, NO_DRIVER_FOUND -> false;
        };
    }

    /** The ride is not over yet. */
    public boolean isOpen() {
        return this == SCHEDULED || isActive();
    }

    /** Happening now. A rider has one of these at most. */
    public boolean isActive() {
        return this == REQUESTED || this == DRIVER_ASSIGNED || this == CAB_ARRIVED || this == IN_RIDE;
    }
}
