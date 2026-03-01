package com.company.pooltaxi.ride;

import com.company.pooltaxi.driver.CarType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RideRequestRepository extends JpaRepository<RideRequest, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select rr from RideRequest rr where rr.id = :id")
    Optional<RideRequest> findByIdForUpdate(@Param("id") UUID id);

    @Modifying
    @Query("update RideRequest rr set rr.status = :status where rr.id in :ids")
    int updateStatusByIds(@Param("ids") Collection<UUID> ids, @Param("status") RideRequestStatus status);

    @Query("""
            select rr from RideRequest rr
            where rr.status = :status
              and rr.lane.id in :laneIds
              and (rr.preferredCarType is null or rr.preferredCarType = :driverCarType)
            order by rr.createdAt asc
            """)
    List<RideRequest> findOpenForDriver(@Param("status") RideRequestStatus status,
                                        @Param("laneIds") Collection<UUID> laneIds,
                                        @Param("driverCarType") CarType driverCarType);

    List<RideRequest> findAllByRiderIdOrderByCreatedAtDesc(UUID riderId);
}
