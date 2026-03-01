package com.company.pooltaxi.driver;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DriverLaneRepository extends JpaRepository<DriverLane, UUID> {
    void deleteByDriverId(UUID driverId);

    List<DriverLane> findByDriverId(UUID driverId);

    boolean existsByDriverIdAndLaneId(UUID driverId, UUID laneId);
}
