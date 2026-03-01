package com.company.pooltaxi.ride;

import java.time.Instant;
import java.util.UUID;

public record RiderRequestItemResponse(
        UUID rideRequestId,
        String fromCity,
        String toCity,
        String pickupAddress,
        String dropoffAddress,
        Instant desiredDepartureTime,
        int seats,
        long fareAmountUzs,
        RideRequestStatus status,
        UUID tripId
) {
}
