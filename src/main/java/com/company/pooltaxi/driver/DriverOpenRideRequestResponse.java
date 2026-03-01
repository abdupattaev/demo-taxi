package com.company.pooltaxi.driver;

import com.company.pooltaxi.ride.AddressType;
import com.company.pooltaxi.ride.RideRequest;

import java.time.Instant;
import java.util.UUID;

public record DriverOpenRideRequestResponse(
        UUID rideRequestId,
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
        CarType preferredCarType
) {
    static DriverOpenRideRequestResponse from(RideRequest rideRequest) {
        return new DriverOpenRideRequestResponse(
                rideRequest.getId(),
                rideRequest.getRider().getId(),
                rideRequest.getLane().getId(),
                rideRequest.getPickupAddress(),
                rideRequest.getPickupRegion() == null ? null : rideRequest.getPickupRegion().getId(),
                rideRequest.getPickupDistrict() == null ? null : rideRequest.getPickupDistrict().getId(),
                rideRequest.getPickupStreet(),
                rideRequest.getPickupAddressType(),
                rideRequest.getDropoffAddress(),
                rideRequest.getDropoffRegion() == null ? null : rideRequest.getDropoffRegion().getId(),
                rideRequest.getDropoffDistrict() == null ? null : rideRequest.getDropoffDistrict().getId(),
                rideRequest.getDropoffStreet(),
                rideRequest.getDropoffAddressType(),
                rideRequest.getDesiredDepartureTime(),
                rideRequest.getSeats(),
                rideRequest.getPreferredCarType()
        );
    }
}
