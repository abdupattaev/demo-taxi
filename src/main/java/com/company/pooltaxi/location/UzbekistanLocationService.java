package com.company.pooltaxi.location;

import com.company.pooltaxi.common.error.NotFoundException;
import com.company.pooltaxi.common.error.ValidationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UzbekistanLocationService {
    private final UzRegionRepository uzRegionRepository;
    private final UzDistrictRepository uzDistrictRepository;

    public UzbekistanLocationService(UzRegionRepository uzRegionRepository, UzDistrictRepository uzDistrictRepository) {
        this.uzRegionRepository = uzRegionRepository;
        this.uzDistrictRepository = uzDistrictRepository;
    }

    public List<UzRegion> listRegions() {
        return uzRegionRepository.findAllByOrderByNameUzAsc();
    }

    public List<UzDistrict> listDistricts(UUID regionId, UzDistrictType type) {
        if (regionId != null && type != null) {
            return uzDistrictRepository.findAllByRegionIdAndTypeOrderByNameUzAsc(regionId, type);
        }
        if (regionId != null) {
            return uzDistrictRepository.findAllByRegionIdOrderByNameUzAsc(regionId);
        }
        if (type != null) {
            return uzDistrictRepository.findAllByTypeOrderByNameUzAsc(type);
        }
        return uzDistrictRepository.findAll().stream().sorted((a, b) -> a.getNameUz().compareToIgnoreCase(b.getNameUz())).toList();
    }

    public UzRegion getRegionById(UUID regionId) {
        return uzRegionRepository.findById(regionId)
                .orElseThrow(() -> new NotFoundException("Uzbekistan region not found: " + regionId));
    }

    public UzDistrict getDistrictById(UUID districtId) {
        return uzDistrictRepository.findById(districtId)
                .orElseThrow(() -> new NotFoundException("Uzbekistan district not found: " + districtId));
    }

    public void validateDistrictBelongsToRegion(UUID regionId, UUID districtId, String fieldName) {
        if (districtId == null) {
            return;
        }
        if (regionId == null) {
            throw new ValidationException(fieldName + " district cannot be set without region");
        }
        uzDistrictRepository.findByIdAndRegionId(districtId, regionId)
                .orElseThrow(() -> new ValidationException(fieldName + " district does not belong to selected region"));
    }

    @Transactional
    public UzRegion upsertRegion(String nameUz, String nameEn, String nameRu, UzRegionType type) {
        UzRegion region = uzRegionRepository.findByNameEn(nameEn).orElseGet(UzRegion::new);
        region.setNameUz(nameUz);
        region.setNameEn(nameEn);
        region.setNameRu(nameRu);
        region.setType(type);
        return uzRegionRepository.save(region);
    }

    @Transactional
    public UzDistrict upsertDistrict(UzRegion region, String nameUz, String nameEn, String nameRu, UzDistrictType type) {
        UzDistrict district = uzDistrictRepository.findByRegionIdAndNameUz(region.getId(), nameUz).orElseGet(UzDistrict::new);
        district.setRegion(region);
        district.setNameUz(nameUz);
        district.setNameEn(nameEn);
        district.setNameRu(nameRu);
        district.setType(type);
        return uzDistrictRepository.save(district);
    }
}
