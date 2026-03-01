package com.company.pooltaxi.location;

import java.util.UUID;

public record LaneResponse(
        UUID id,
        UUID fromCityId,
        UUID toCityId
) {
    static LaneResponse from(Lane lane) {
        return new LaneResponse(lane.getId(), lane.getFromCity().getId(), lane.getToCity().getId());
    }
}
