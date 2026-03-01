package com.company.pooltaxi.trip;

import com.company.pooltaxi.common.error.ConflictException;
import com.company.pooltaxi.common.error.NotFoundException;
import com.company.pooltaxi.ride.RideRequestRepository;
import com.company.pooltaxi.ride.RideRequestStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TripService {
    private final TripRepository tripRepository;
    private final TripStopRepository tripStopRepository;
    private final RideRequestRepository rideRequestRepository;

    public TripService(TripRepository tripRepository,
                       TripStopRepository tripStopRepository,
                       RideRequestRepository rideRequestRepository) {
        this.tripRepository = tripRepository;
        this.tripStopRepository = tripStopRepository;
        this.rideRequestRepository = rideRequestRepository;
    }

    public Trip get(UUID tripId) {
        return tripRepository.findById(tripId).orElseThrow(() -> new NotFoundException("Trip not found: " + tripId));
    }

    @Transactional
    public Trip startTrip(UUID tripId, UUID driverId) {
        Trip trip = tripRepository.findByIdForUpdate(tripId).orElseThrow(() -> new NotFoundException("Trip not found: " + tripId));
        if (trip.getStatus() != TripStatus.CONFIRMED) {
            throw new ConflictException("Trip can only be started from CONFIRMED");
        }
        if (trip.getDriver() == null || !trip.getDriver().getId().equals(driverId)) {
            throw new ConflictException("Driver is not assigned to this trip");
        }
        trip.setStatus(TripStatus.IN_PROGRESS);
        return tripRepository.save(trip);
    }

    @Transactional
    public Trip completeTrip(UUID tripId, UUID driverId) {
        Trip trip = tripRepository.findByIdForUpdate(tripId).orElseThrow(() -> new NotFoundException("Trip not found: " + tripId));
        if (trip.getStatus() != TripStatus.IN_PROGRESS) {
            throw new ConflictException("Trip can only be completed from IN_PROGRESS");
        }
        if (trip.getDriver() == null || !trip.getDriver().getId().equals(driverId)) {
            throw new ConflictException("Driver is not assigned to this trip");
        }
        trip.setStatus(TripStatus.DONE);
        tripRepository.save(trip);

        rideRequestRepository.updateStatusByIds(tripStopRepository.findRideRequestIdsByTripId(trip.getId()), RideRequestStatus.COMPLETED);
        return trip;
    }
}
