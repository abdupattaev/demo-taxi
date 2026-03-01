package com.company.pooltaxi.rider;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateRiderRequest(
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Size(max = 40) String phone
) {
}
