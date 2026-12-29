package com.example.contracts;

/** {@code carType} is empty until the driver adds a car. A suspended driver counts as {@code DENIED}. */
public record DriverProfileChanged(EventMeta meta, Long driverId, DriverApprovalStatus approvalStatus, CarType carType) implements Event {

    public static DriverProfileChanged of(Long driverId, DriverApprovalStatus approvalStatus, CarType carType) {
        return new DriverProfileChanged(EventMeta.of(Topics.DRIVER_PROFILE), driverId, approvalStatus, carType);
    }

    @Override
    public String key() {
        return driverId.toString();
    }
}
