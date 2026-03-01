package com.company.pooltaxi.location;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/uz")
public class UzbekistanLocationController {
    private final UzbekistanLocationService uzbekistanLocationService;

    public UzbekistanLocationController(UzbekistanLocationService uzbekistanLocationService) {
        this.uzbekistanLocationService = uzbekistanLocationService;
    }

    @GetMapping("/regions")
    public List<UzRegionResponse> listRegions() {
        return uzbekistanLocationService.listRegions().stream().map(UzRegionResponse::from).toList();
    }

    @GetMapping("/regions/{regionId}/districts")
    public List<UzDistrictResponse> listDistrictsByRegion(@PathVariable UUID regionId,
                                                           @RequestParam(required = false) UzDistrictType type) {
        return uzbekistanLocationService.listDistricts(regionId, type).stream().map(UzDistrictResponse::from).toList();
    }

    @GetMapping("/districts")
    public List<UzDistrictResponse> listDistricts(@RequestParam(required = false) UUID regionId,
                                                  @RequestParam(required = false) UzDistrictType type) {
        return uzbekistanLocationService.listDistricts(regionId, type).stream().map(UzDistrictResponse::from).toList();
    }
}
