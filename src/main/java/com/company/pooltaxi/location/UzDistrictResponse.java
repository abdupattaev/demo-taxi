package com.company.pooltaxi.location;

import java.util.UUID;

public record UzDistrictResponse(
        UUID id,
        UUID regionId,
        String nameUz,
        String nameEn,
        String nameRu,
        UzDistrictType type
) {
    public static UzDistrictResponse from(UzDistrict district) {
        return new UzDistrictResponse(
                district.getId(),
                district.getRegion().getId(),
                district.getNameUz(),
                district.getNameEn(),
                district.getNameRu(),
                district.getType()
        );
    }
}
