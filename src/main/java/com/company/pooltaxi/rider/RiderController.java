package com.company.pooltaxi.rider;

import com.company.pooltaxi.ride.RideRequestService;
import com.company.pooltaxi.ride.RiderRequestsSummaryResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/riders")
public class RiderController {
    private final RiderService riderService;
    private final RideRequestService rideRequestService;

    public RiderController(RiderService riderService, RideRequestService rideRequestService) {
        this.riderService = riderService;
        this.rideRequestService = rideRequestService;
    }

    @PostMapping
    public RiderResponse create(@Valid @RequestBody CreateRiderRequest request) {
        return RiderResponse.from(riderService.create(request));
    }

    @GetMapping("/{riderId}")
    public RiderResponse get(@PathVariable UUID riderId) {
        return RiderResponse.from(riderService.getById(riderId));
    }

    @GetMapping("/{riderId}/requests")
    public RiderRequestsSummaryResponse getRequestsSummary(@PathVariable UUID riderId) {
        return rideRequestService.getRiderRequestsSummary(riderId);
    }
}
