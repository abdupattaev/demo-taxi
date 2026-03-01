package com.company.pooltaxi.driver;

import com.company.pooltaxi.common.error.ConflictException;
import com.company.pooltaxi.common.error.NotFoundException;
import com.company.pooltaxi.location.Lane;
import com.company.pooltaxi.location.LaneService;
import com.company.pooltaxi.ride.RideRequest;
import com.company.pooltaxi.ride.RideRequestRepository;
import com.company.pooltaxi.ride.RideRequestResponse;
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
public class DriverService {
    private static final int DEFAULT_MIN_CONFIRM = 3;
    private static final int DEFAULT_MAX_SEATS = 4;

    private final DriverRepository driverRepository;
    private final DriverLaneRepository driverLaneRepository;
    private final LaneService laneService;
    private final TripRepository tripRepository;
    private final RideRequestRepository rideRequestRepository;
    private final TripStopRepository tripStopRepository;

    public DriverService(DriverRepository driverRepository,
                         DriverLaneRepository driverLaneRepository,
                         LaneService laneService,
                         TripRepository tripRepository,
                         RideRequestRepository rideRequestRepository,
                         TripStopRepository tripStopRepository) {
        this.driverRepository = driverRepository;
        this.driverLaneRepository = driverLaneRepository;
        this.laneService = laneService;
        this.tripRepository = tripRepository;
        this.rideRequestRepository = rideRequestRepository;
        this.tripStopRepository = tripStopRepository;
    }

    public Driver create(CreateDriverRequest request) {
        Driver driver = new Driver();
        driver.setFullName(request.fullName());
        driver.setPhone(request.phone());
        driver.setActive(request.active());
        driver.setVehicleCapacity(request.vehicleCapacity());
        driver.setCarType(request.carType());
        return driverRepository.save(driver);
    }

    @Transactional
    public void setLanes(UUID driverId, List<UUID> laneIds) {
        Driver driver = getById(driverId);
        driverLaneRepository.deleteByDriverId(driver.getId());
        for (UUID laneId : laneIds) {
            Lane lane = laneService.getById(laneId);
            DriverLane driverLane = new DriverLane();
            driverLane.setDriver(driver);
            driverLane.setLane(lane);
            driverLaneRepository.save(driverLane);
        }
    }

    public Driver getById(UUID driverId) {
        return driverRepository.findById(driverId).orElseThrow(() -> new NotFoundException("Driver not found: " + driverId));
    }

    public DriverResponse getDriver(UUID driverId) {
        Driver driver = getById(driverId);
        List<UUID> laneIds = driverLaneRepository.findByDriverId(driverId).stream().map(dl -> dl.getLane().getId()).toList();
        return DriverResponse.from(driver, laneIds);
    }

    public List<Trip> listUpcomingTrips(UUID driverId) {
        getById(driverId);
        return tripRepository.findByDriverIdAndStatusIn(driverId, List.of(TripStatus.CONFIRMED, TripStatus.IN_PROGRESS));
    }

    public List<DriverOpenRideRequestResponse> listOpenRideRequests(UUID driverId) {
        Driver driver = getById(driverId);
        List<UUID> laneIds = driverLaneRepository.findByDriverId(driverId).stream().map(dl -> dl.getLane().getId()).toList();
        if (laneIds.isEmpty()) {
            return List.of();
        }
        return rideRequestRepository.findOpenForDriver(RideRequestStatus.PENDING_POOL, laneIds, driver.getCarType())
                .stream()
                .map(DriverOpenRideRequestResponse::from)
                .toList();
    }

    @Transactional
    public RideRequestResponse acceptRideRequest(UUID driverId, UUID rideRequestId) {
        Driver driver = getById(driverId);
        if (!driver.isActive()) {
            throw new ConflictException("Driver is not active");
        }

        RideRequest rideRequest = rideRequestRepository.findByIdForUpdate(rideRequestId)
                .orElseThrow(() -> new NotFoundException("Ride request not found: " + rideRequestId));

        if (rideRequest.getStatus() != RideRequestStatus.PENDING_POOL) {
            throw new ConflictException("Ride request is already taken");
        }
        if (!driverLaneRepository.existsByDriverIdAndLaneId(driverId, rideRequest.getLane().getId())) {
            throw new ConflictException("Driver does not serve this lane");
        }
        if (rideRequest.getPreferredCarType() != null && rideRequest.getPreferredCarType() != driver.getCarType()) {
            throw new ConflictException("Ride request requires a different car type");
        }

        Trip trip = findDriverFormingTripWithCapacity(driver, rideRequest)
                .orElseGet(() -> createDriverFormingTrip(driver, rideRequest));

        TripStop tripStop = new TripStop();
        tripStop.setTrip(trip);
        tripStop.setRideRequest(rideRequest);
        tripStop.setSeats(rideRequest.getSeats());
        tripStopRepository.save(tripStop);

        rideRequest.setStatus(RideRequestStatus.ASSIGNED_TO_TRIP);
        rideRequestRepository.save(rideRequest);

        int seatsAfter = tripStopRepository.sumSeatsByTripId(trip.getId());
        if (seatsAfter >= trip.getMinToConfirmSeats()) {
            trip.setStatus(TripStatus.CONFIRMED);
            tripRepository.save(trip);
            List<UUID> rideRequestIds = tripStopRepository.findRideRequestIdsByTripId(trip.getId());
            List<RideRequest> tripRequests = rideRequestRepository.findAllById(rideRequestIds);
            for (RideRequest tripRequest : tripRequests) {
                tripRequest.setStatus(RideRequestStatus.CONFIRMED);
            }
            rideRequestRepository.saveAll(tripRequests);
            return new RideRequestResponse(rideRequest.getId(), RideRequestStatus.CONFIRMED, trip.getId(), rideRequest.getFareAmountUzs());
        }

        return new RideRequestResponse(rideRequest.getId(), RideRequestStatus.ASSIGNED_TO_TRIP, trip.getId(), rideRequest.getFareAmountUzs());
    }

    private Optional<Trip> findDriverFormingTripWithCapacity(Driver driver, RideRequest rideRequest) {
        Instant windowStart = rideRequest.getDesiredDepartureTime().minus(Duration.ofMinutes(60));
        Instant windowEnd = rideRequest.getDesiredDepartureTime().plus(Duration.ofMinutes(60));
        List<Trip> trips = tripRepository.findDriverTripsForUpdate(driver.getId(), rideRequest.getLane(), TripStatus.FORMING, windowStart, windowEnd);
        for (Trip trip : trips) {
            int currentSeats = tripStopRepository.sumSeatsByTripId(trip.getId());
            if (currentSeats + rideRequest.getSeats() <= trip.getMaxSeats()) {
                return Optional.of(trip);
            }
        }
        return Optional.empty();
    }

    private Trip createDriverFormingTrip(Driver driver, RideRequest rideRequest) {
        Trip trip = new Trip();
        trip.setLane(rideRequest.getLane());
        trip.setDriver(driver);
        trip.setDepartureTime(rideRequest.getDesiredDepartureTime());
        trip.setStatus(TripStatus.FORMING);
        trip.setCapacitySeats(driver.getVehicleCapacity());
        trip.setMinToConfirmSeats(DEFAULT_MIN_CONFIRM);
        trip.setMaxSeats(Math.min(DEFAULT_MAX_SEATS, driver.getVehicleCapacity()));
        return tripRepository.save(trip);
    }
}
