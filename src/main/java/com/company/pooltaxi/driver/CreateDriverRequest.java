package com.company.pooltaxi.driver;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateDriverRequest(
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Size(max = 40) String phone,
        boolean active,
        @Min(4) @Max(12) int vehicleCapacity,
        @NotNull CarType carType
) {
}
