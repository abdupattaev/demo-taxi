package com.company.pooltaxi.location;

import java.util.UUID;

public record CityResponse(
        UUID id,
        String name,
        String state,
        String country,
        boolean active
) {
    static CityResponse from(City city) {
        return new CityResponse(city.getId(), city.getName(), city.getState(), city.getCountry(), city.isActive());
    }
}
