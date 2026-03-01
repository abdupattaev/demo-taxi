package com.company.pooltaxi.ride;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CancelRideRequestRequest(
        @NotNull UUID riderId
) {
}
