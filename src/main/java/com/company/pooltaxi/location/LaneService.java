package com.company.pooltaxi.location;

import com.company.pooltaxi.common.error.ConflictException;
import com.company.pooltaxi.common.error.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class LaneService {
    private final LaneRepository laneRepository;
    private final CityService cityService;

    public LaneService(LaneRepository laneRepository, CityService cityService) {
        this.laneRepository = laneRepository;
        this.cityService = cityService;
    }

    public Lane create(CreateLaneRequest request) {
        laneRepository.findByFromCityIdAndToCityId(request.fromCityId(), request.toCityId())
                .ifPresent(existing -> {
                    throw new ConflictException("Lane already exists");
                });
        Lane lane = new Lane();
        lane.setFromCity(cityService.getById(request.fromCityId()));
        lane.setToCity(cityService.getById(request.toCityId()));
        return laneRepository.save(lane);
    }

    public List<Lane> list(UUID fromCityId, UUID toCityId) {
        if (fromCityId != null && toCityId != null) {
            return laneRepository.findAllByFromCityIdAndToCityId(fromCityId, toCityId);
        }
        return laneRepository.findAll();
    }

    public Lane getById(UUID id) {
        return laneRepository.findById(id).orElseThrow(() -> new NotFoundException("Lane not found: " + id));
    }

    public Lane getByCities(UUID fromCityId, UUID toCityId) {
        return laneRepository.findByFromCityIdAndToCityId(fromCityId, toCityId)
                .orElseThrow(() -> new NotFoundException("Lane not found for cities"));
    }
}
