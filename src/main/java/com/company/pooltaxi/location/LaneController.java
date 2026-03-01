package com.company.pooltaxi.location;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/lanes")
public class LaneController {
    private final LaneService laneService;

    public LaneController(LaneService laneService) {
        this.laneService = laneService;
    }

    @PostMapping
    public LaneResponse create(@Valid @RequestBody CreateLaneRequest request) {
        return LaneResponse.from(laneService.create(request));
    }

    @GetMapping
    public List<LaneResponse> list(@RequestParam(required = false) UUID fromCityId,
                                   @RequestParam(required = false) UUID toCityId) {
        return laneService.list(fromCityId, toCityId).stream().map(LaneResponse::from).toList();
    }
}
