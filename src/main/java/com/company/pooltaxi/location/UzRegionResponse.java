package com.company.pooltaxi.location;

import java.util.UUID;

public record UzRegionResponse(
        UUID id,
        String nameUz,
        String nameEn,
        String nameRu,
        UzRegionType type
) {
    public static UzRegionResponse from(UzRegion region) {
        return new UzRegionResponse(
                region.getId(),
                region.getNameUz(),
                region.getNameEn(),
                region.getNameRu(),
                region.getType()
        );
    }
}
