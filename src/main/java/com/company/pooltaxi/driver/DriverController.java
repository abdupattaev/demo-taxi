package com.company.pooltaxi.driver;

import com.company.pooltaxi.ride.RideRequestResponse;
import com.company.pooltaxi.trip.TripResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/drivers")
public class DriverController {
    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @PostMapping
    public DriverResponse create(@Valid @RequestBody CreateDriverRequest request) {
        Driver driver = driverService.create(request);
        return DriverResponse.from(driver, List.of());
    }

    @PostMapping("/{driverId}/lanes")
    public DriverResponse setLanes(@PathVariable UUID driverId, @Valid @RequestBody SetDriverLanesRequest request) {
        driverService.setLanes(driverId, request.laneIds());
        return driverService.getDriver(driverId);
    }

    @GetMapping("/{driverId}")
    public DriverResponse getDriver(@PathVariable UUID driverId) {
        return driverService.getDriver(driverId);
    }

    @GetMapping("/{driverId}/trips")
    public List<TripResponse> listTrips(@PathVariable UUID driverId) {
        return driverService.listUpcomingTrips(driverId).stream().map(TripResponse::from).toList();
    }

    @GetMapping("/{driverId}/open-requests")
    public List<DriverOpenRideRequestResponse> listOpenRequests(@PathVariable UUID driverId) {
        return driverService.listOpenRideRequests(driverId);
    }

    @PostMapping("/{driverId}/ride-requests/{rideRequestId}/accept")
    public RideRequestResponse acceptRequest(@PathVariable UUID driverId, @PathVariable UUID rideRequestId) {
        return driverService.acceptRideRequest(driverId, rideRequestId);
    }
}
