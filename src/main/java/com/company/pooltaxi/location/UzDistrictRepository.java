package com.company.pooltaxi.location;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UzDistrictRepository extends JpaRepository<UzDistrict, UUID> {
    List<UzDistrict> findAllByRegionIdOrderByNameUzAsc(UUID regionId);

    List<UzDistrict> findAllByRegionIdAndTypeOrderByNameUzAsc(UUID regionId, UzDistrictType type);

    List<UzDistrict> findAllByTypeOrderByNameUzAsc(UzDistrictType type);

    Optional<UzDistrict> findByRegionIdAndNameUz(UUID regionId, String nameUz);

    Optional<UzDistrict> findByIdAndRegionId(UUID id, UUID regionId);
}
