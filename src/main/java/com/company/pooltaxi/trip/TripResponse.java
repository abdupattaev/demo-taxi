package com.company.pooltaxi.trip;

import java.time.Instant;
import java.util.UUID;

public record TripResponse(
        UUID tripId,
        UUID laneId,
        UUID driverId,
        Instant departureTime,
        TripStatus status,
        int capacitySeats,
        int minToConfirmSeats,
        int maxSeats
) {
    public static TripResponse from(Trip trip) {
        return new TripResponse(
                trip.getId(),
                trip.getLane().getId(),
                trip.getDriver() == null ? null : trip.getDriver().getId(),
                trip.getDepartureTime(),
                trip.getStatus(),
                trip.getCapacitySeats(),
                trip.getMinToConfirmSeats(),
                trip.getMaxSeats()
        );
    }
}
