package com.company.pooltaxi.trip;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/trips")
public class TripController {
    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @GetMapping("/{tripId}")
    public TripResponse get(@PathVariable UUID tripId) {
        return TripResponse.from(tripService.get(tripId));
    }

    @PostMapping("/{tripId}/start")
    public TripResponse start(@PathVariable UUID tripId, @Valid @RequestBody DriverTripActionRequest request) {
        return TripResponse.from(tripService.startTrip(tripId, request.driverId()));
    }

    @PostMapping("/{tripId}/complete")
    public TripResponse complete(@PathVariable UUID tripId, @Valid @RequestBody DriverTripActionRequest request) {
        return TripResponse.from(tripService.completeTrip(tripId, request.driverId()));
    }
}
