package com.company.pooltaxi.location;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UzRegionRepository extends JpaRepository<UzRegion, UUID> {
    List<UzRegion> findAllByOrderByNameUzAsc();

    Optional<UzRegion> findByNameEn(String nameEn);
}
