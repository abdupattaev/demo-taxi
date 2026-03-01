package com.company.pooltaxi.trip;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DriverTripActionRequest(
        @NotNull UUID driverId
) {
}
