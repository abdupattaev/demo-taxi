package com.company.pooltaxi.rider;

import java.util.UUID;

public record RiderResponse(
        UUID id,
        String fullName,
        String phone
) {
    static RiderResponse from(Rider rider) {
        return new RiderResponse(rider.getId(), rider.getFullName(), rider.getPhone());
    }
}
