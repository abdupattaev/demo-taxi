package com.company.pooltaxi.driver;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record SetDriverLanesRequest(
        @NotEmpty List<UUID> laneIds
) {
}
