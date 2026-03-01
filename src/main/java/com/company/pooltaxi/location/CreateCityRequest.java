package com.company.pooltaxi.location;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCityRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 120) String state,
        @NotBlank @Size(max = 120) String country,
        boolean active
) {
}
