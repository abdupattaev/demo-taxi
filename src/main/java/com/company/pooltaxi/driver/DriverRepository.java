package com.company.pooltaxi.driver;

import com.company.pooltaxi.location.Lane;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface DriverRepository extends JpaRepository<Driver, UUID> {

    @Query("""
            select d from Driver d
            join DriverLane dl on dl.driver = d
            where d.active = true and dl.lane = :lane
            order by d.createdAt asc
            """)
    Optional<Driver> findFirstAvailableForLane(Lane lane);
}
