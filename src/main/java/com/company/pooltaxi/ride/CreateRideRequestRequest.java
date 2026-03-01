package com.company.pooltaxi.ride;

import com.company.pooltaxi.driver.CarType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record CreateRideRequestRequest(
        @NotNull UUID riderId,
        UUID laneId,
        UUID fromCityId,
        UUID toCityId,
        @NotBlank @Size(max = 255) String pickupAddress,
        UUID pickupRegionId,
        UUID pickupDistrictId,
        @Size(max = 255) String pickupStreet,
        AddressType pickupAddressType,
        @NotBlank @Size(max = 500) String dropoffAddress,
        UUID dropoffRegionId,
        UUID dropoffDistrictId,
        @Size(max = 255) String dropoffStreet,
        AddressType dropoffAddressType,
        @NotNull Instant desiredDepartureTime,
        @Min(1) @Max(4) int seats,
        CarType preferredCarType
) {
}
