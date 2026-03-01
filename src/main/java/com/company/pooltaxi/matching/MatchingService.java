package com.company.pooltaxi.matching;

import com.company.pooltaxi.common.error.NotFoundException;
import com.company.pooltaxi.driver.Driver;
import com.company.pooltaxi.driver.DriverRepository;
import com.company.pooltaxi.location.Lane;
import com.company.pooltaxi.ride.RideRequest;
import com.company.pooltaxi.ride.RideRequestRepository;
import com.company.pooltaxi.ride.RideRequestStatus;
import com.company.pooltaxi.trip.Trip;
import com.company.pooltaxi.trip.TripRepository;
import com.company.pooltaxi.trip.TripStatus;
import com.company.pooltaxi.trip.TripStop;
import com.company.pooltaxi.trip.TripStopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class MatchingService {
    private static final int DEFAULT_MIN_CONFIRM = 3;
    private static final int DEFAULT_MAX_SEATS = 4;

    private final RideRequestRepository rideRequestRepository;
    private final TripRepository tripRepository;
    private final TripStopRepository tripStopRepository;
    private final DriverRepository driverRepository;

    public MatchingService(RideRequestRepository rideRequestRepository,
                           TripRepository tripRepository,
                           TripStopRepository tripStopRepository,
                           DriverRepository driverRepository) {
        this.rideRequestRepository = rideRequestRepository;
        this.tripRepository = tripRepository;
        this.tripStopRepository = tripStopRepository;
        this.driverRepository = driverRepository;
    }

    @Transactional
    public PlacementResult tryPlace(UUID rideRequestId) {
        RideRequest request = rideRequestRepository.findByIdForUpdate(rideRequestId)
                .orElseThrow(() -> new NotFoundException("Ride request not found: " + rideRequestId));

        if (request.getStatus() != RideRequestStatus.PENDING_POOL) {
            Optional<TripStop> stop = tripStopRepository.findByRideRequestId(request.getId());
            return new PlacementResult(request.getId(), stop.map(s -> s.getTrip().getId()).orElse(null), request.getStatus());
        }

        Instant windowStart = request.getDesiredDepartureTime().minus(Duration.ofMinutes(60));
        Instant windowEnd = request.getDesiredDepartureTime().plus(Duration.ofMinutes(60));
        Lane lane = request.getLane();

        Trip trip = pickTripWithCapacity(lane, windowStart, windowEnd, request.getSeats())
                .orElseGet(() -> createFormingTrip(lane, request.getDesiredDepartureTime()));

        TripStop stop = new TripStop();
        stop.setTrip(trip);
        stop.setRideRequest(request);
        stop.setSeats(request.getSeats());
        tripStopRepository.save(stop);

        request.setStatus(RideRequestStatus.ASSIGNED_TO_TRIP);
        rideRequestRepository.save(request);

        int seatsAfter = tripStopRepository.sumSeatsByTripId(trip.getId());
        if (seatsAfter >= trip.getMinToConfirmSeats()) {
            Optional<Driver> maybeDriver = driverRepository.findFirstAvailableForLane(trip.getLane());
            if (maybeDriver.isPresent()) {
                Driver driver = maybeDriver.get();
                int effectiveMaxSeats = Math.min(DEFAULT_MAX_SEATS, driver.getVehicleCapacity());
                if (seatsAfter > effectiveMaxSeats) {
                    return new PlacementResult(request.getId(), trip.getId(), RideRequestStatus.ASSIGNED_TO_TRIP);
                }
                trip.setDriver(driver);
                trip.setCapacitySeats(driver.getVehicleCapacity());
                trip.setMaxSeats(effectiveMaxSeats);
                trip.setStatus(TripStatus.CONFIRMED);
                tripRepository.save(trip);
                List<UUID> rideRequestIds = tripStopRepository.findRideRequestIdsByTripId(trip.getId());
                List<RideRequest> rideRequests = rideRequestRepository.findAllById(rideRequestIds);
                for (RideRequest rideRequest : rideRequests) {
                    rideRequest.setStatus(RideRequestStatus.CONFIRMED);
                }
                rideRequestRepository.saveAll(rideRequests);
                return new PlacementResult(request.getId(), trip.getId(), RideRequestStatus.CONFIRMED);
            }
        }

        return new PlacementResult(request.getId(), trip.getId(), RideRequestStatus.ASSIGNED_TO_TRIP);
    }

    private Optional<Trip> pickTripWithCapacity(Lane lane, Instant windowStart, Instant windowEnd, int seatsNeeded) {
        List<Trip> trips = tripRepository.findTripsForUpdate(lane, TripStatus.FORMING, windowStart, windowEnd);
        for (Trip trip : trips) {
            int currentSeats = tripStopRepository.sumSeatsByTripId(trip.getId());
            if (currentSeats + seatsNeeded <= trip.getMaxSeats()) {
                return Optional.of(trip);
            }
        }
        return Optional.empty();
    }

    private Trip createFormingTrip(Lane lane, Instant departureTime) {
        Trip trip = new Trip();
        trip.setLane(lane);
        trip.setDepartureTime(departureTime);
        trip.setStatus(TripStatus.FORMING);
        trip.setCapacitySeats(DEFAULT_MAX_SEATS);
        trip.setMinToConfirmSeats(DEFAULT_MIN_CONFIRM);
        trip.setMaxSeats(DEFAULT_MAX_SEATS);
        return tripRepository.save(trip);
    }
}
