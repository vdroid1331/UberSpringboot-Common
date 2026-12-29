package com.example.contracts;

/** What a rider can book. Each has its own price list. */
public enum ServiceType {
    RIDE,
    /** Shared with others who go the same way. */
    POOL,
    /** A car with a driver for some hours. */
    RENTAL,
    INTERCITY,
    /** The car brings a parcel, and nobody rides along. */
    PARCEL
}
