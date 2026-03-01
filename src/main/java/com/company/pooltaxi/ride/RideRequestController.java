package com.company.pooltaxi.ride;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ride-requests")
public class RideRequestController {
    private final RideRequestService rideRequestService;

    public RideRequestController(RideRequestService rideRequestService) {
        this.rideRequestService = rideRequestService;
    }

    @PostMapping
    public RideRequestResponse create(@Valid @RequestBody CreateRideRequestRequest request) {
        return rideRequestService.createRideRequest(request);
    }

    @GetMapping("/{id}")
    public RideRequestDetailsResponse get(@PathVariable UUID id) {
        return rideRequestService.get(id);
    }

    @PostMapping("/{id}/cancel")
    public RideRequestResponse cancel(@PathVariable UUID id, @Valid @RequestBody CancelRideRequestRequest request) {
        return rideRequestService.cancel(id, request.riderId());
    }
}
