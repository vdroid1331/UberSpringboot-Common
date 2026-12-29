package com.example.contracts;

import java.util.Set;

/** {@code carType} is empty until the driver adds a car. A suspended driver counts as {@code DENIED}. */
public record DriverProfileChanged(EventMeta meta, Long driverId, DriverApprovalStatus approvalStatus, CarType carType, Set<ServiceType> services) implements Event {

    public static DriverProfileChanged of(Long driverId, DriverApprovalStatus approvalStatus, CarType carType, Set<ServiceType> services) {
        return new DriverProfileChanged(EventMeta.of(Topics.DRIVER_PROFILE), driverId, approvalStatus, carType, services);
    }

    @Override
    public String key() {
        return driverId.toString();
    }
}
