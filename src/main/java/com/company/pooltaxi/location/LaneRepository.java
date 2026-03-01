package com.company.pooltaxi.location;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LaneRepository extends JpaRepository<Lane, UUID> {
    Optional<Lane> findByFromCityIdAndToCityId(UUID fromCityId, UUID toCityId);

    List<Lane> findAllByFromCityIdAndToCityId(UUID fromCityId, UUID toCityId);
}
