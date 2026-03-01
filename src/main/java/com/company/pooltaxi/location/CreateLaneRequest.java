package com.company.pooltaxi.location;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateLaneRequest(
        @NotNull UUID fromCityId,
        @NotNull UUID toCityId
) {
}
