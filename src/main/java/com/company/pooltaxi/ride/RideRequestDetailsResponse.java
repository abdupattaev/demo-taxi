package com.company.pooltaxi.ride;

import com.company.pooltaxi.driver.CarType;

import java.time.Instant;
import java.util.UUID;

public record RideRequestDetailsResponse(
        UUID id,
        UUID riderId,
        UUID laneId,
        String pickupAddress,
        UUID pickupRegionId,
        UUID pickupDistrictId,
        String pickupStreet,
        AddressType pickupAddressType,
        String dropoffAddress,
        UUID dropoffRegionId,
        UUID dropoffDistrictId,
        String dropoffStreet,
        AddressType dropoffAddressType,
        Instant desiredDepartureTime,
        int seats,
        long fareAmountUzs,
        CarType preferredCarType,
        RideRequestStatus status,
        UUID tripId
) {
}
