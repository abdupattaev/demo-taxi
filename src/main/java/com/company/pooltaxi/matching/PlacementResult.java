package com.company.pooltaxi.matching;

import com.company.pooltaxi.ride.RideRequestStatus;

import java.util.UUID;

public record PlacementResult(
        UUID rideRequestId,
        UUID tripId,
        RideRequestStatus status
) {
}
