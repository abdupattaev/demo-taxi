package com.company.pooltaxi.driver;

import java.util.List;
import java.util.UUID;

public record DriverResponse(
        UUID id,
        String fullName,
        String phone,
        boolean active,
        int vehicleCapacity,
        CarType carType,
        List<UUID> laneIds
) {
    static DriverResponse from(Driver driver, List<UUID> laneIds) {
        return new DriverResponse(
                driver.getId(),
                driver.getFullName(),
                driver.getPhone(),
                driver.isActive(),
                driver.getVehicleCapacity(),
                driver.getCarType(),
                laneIds
        );
    }
}
