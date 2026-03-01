package com.company.pooltaxi.trip;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TripStopRepository extends JpaRepository<TripStop, UUID> {

    @Query("select coalesce(sum(ts.seats), 0) from TripStop ts where ts.trip.id = :tripId")
    Integer sumSeatsByTripId(@Param("tripId") UUID tripId);

    @Query("select ts.rideRequest.id from TripStop ts where ts.trip.id = :tripId")
    List<UUID> findRideRequestIdsByTripId(@Param("tripId") UUID tripId);

    Optional<TripStop> findByRideRequestId(UUID rideRequestId);

    List<TripStop> findAllByRideRequestIdIn(List<UUID> rideRequestIds);

    @Modifying
    void deleteByRideRequestId(UUID rideRequestId);
}
