package com.company.pooltaxi.ride;

import java.util.UUID;

public record RideRequestResponse(
        UUID rideRequestId,
        RideRequestStatus status,
        UUID tripId,
        long fareAmountUzs
) {
}
