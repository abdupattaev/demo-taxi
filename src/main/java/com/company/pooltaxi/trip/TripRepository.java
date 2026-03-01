package com.company.pooltaxi.trip;

import com.company.pooltaxi.location.Lane;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TripRepository extends JpaRepository<Trip, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select t from Trip t
            where t.lane = :lane
              and t.status = :status
              and t.departureTime between :windowStart and :windowEnd
            order by t.departureTime asc, t.createdAt asc
            """)
    List<Trip> findTripsForUpdate(@Param("lane") Lane lane,
                                  @Param("status") TripStatus status,
                                  @Param("windowStart") Instant windowStart,
                                  @Param("windowEnd") Instant windowEnd);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Trip t where t.id = :id")
    Optional<Trip> findByIdForUpdate(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select t from Trip t
            where t.driver.id = :driverId
              and t.lane = :lane
              and t.status = :status
              and t.departureTime between :windowStart and :windowEnd
            order by t.departureTime asc, t.createdAt asc
            """)
    List<Trip> findDriverTripsForUpdate(@Param("driverId") UUID driverId,
                                        @Param("lane") Lane lane,
                                        @Param("status") TripStatus status,
                                        @Param("windowStart") Instant windowStart,
                                        @Param("windowEnd") Instant windowEnd);

    List<Trip> findByDriverIdAndStatusIn(UUID driverId, List<TripStatus> statuses);
}
