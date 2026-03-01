package com.company.pooltaxi.location;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Component
public class UzbekistanGeoJsonImporter implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(UzbekistanGeoJsonImporter.class);
    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]");

    private final ObjectMapper objectMapper;
    private final ResourceLoader resourceLoader;
    private final ResourcePatternResolver resourcePatternResolver;
    private final UzbekistanLocationService uzbekistanLocationService;
    private final UzRegionRepository uzRegionRepository;

    public UzbekistanGeoJsonImporter(ObjectMapper objectMapper,
                                     ResourceLoader resourceLoader,
                                     ResourcePatternResolver resourcePatternResolver,
                                     UzbekistanLocationService uzbekistanLocationService,
                                     UzRegionRepository uzRegionRepository) {
        this.objectMapper = objectMapper;
        this.resourceLoader = resourceLoader;
        this.resourcePatternResolver = resourcePatternResolver;
        this.uzbekistanLocationService = uzbekistanLocationService;
        this.uzRegionRepository = uzRegionRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        if (uzRegionRepository.count() > 0) {
            return;
        }

        importRegions();
        importDistricts();
    }

    private void importRegions() throws IOException {
        JsonNode root = readGeoJson("geojson/uzbekistan_regional.geojson");
        for (JsonNode feature : root.path("features")) {
            JsonNode properties = feature.path("properties");
            String nameUz = text(properties, "ADM1_UZ");
            String nameEn = text(properties, "ADM1_EN");
            if (nameUz == null || nameEn == null) {
                continue;
            }
            uzbekistanLocationService.upsertRegion(
                    nameUz,
                    nameEn,
                    text(properties, "ADM1_RU"),
                    detectRegionType(nameEn)
            );
        }
        log.info("Imported Uzbekistan regions from geojson");
    }

    private void importDistricts() throws IOException {
        List<UzRegion> regions = uzRegionRepository.findAll();
        Resource[] districtResources = resourcePatternResolver.getResources("classpath:geojson/*district*.geojson");

        for (Resource resource : districtResources) {
            String filename = resource.getFilename();
            Optional<UzRegion> regionOpt = resolveRegionForDistrictFile(filename, regions);
            if (regionOpt.isEmpty()) {
                log.warn("Skipping district import for {} because matching region was not found", filename);
                continue;
            }
            UzRegion region = regionOpt.get();
            JsonNode root = readGeoJson(resource);
            for (JsonNode feature : root.path("features")) {
                JsonNode properties = feature.path("properties");
                String nameUz = text(properties, "ADM2_UZ");
                String nameEn = text(properties, "ADM2_EN");
                if (nameUz == null || nameEn == null) {
                    continue;
                }
                uzbekistanLocationService.upsertDistrict(
                        region,
                        nameUz,
                        nameEn,
                        text(properties, "ADM2_RU"),
                        detectDistrictType(nameUz, nameEn)
                );
            }
        }
        log.info("Imported Uzbekistan districts from geojson");
    }

    private JsonNode readGeoJson(String classpathLocation) throws IOException {
        Resource resource = resourceLoader.getResource("classpath:" + classpathLocation);
        return readGeoJson(resource);
    }

    private JsonNode readGeoJson(Resource resource) throws IOException {
        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readTree(inputStream);
        }
    }

    private static String text(JsonNode properties, String field) {
        String value = properties.path(field).asText(null);
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static UzRegionType detectRegionType(String nameEn) {
        String normalized = nameEn.toLowerCase();
        if (normalized.contains("city")) {
            return UzRegionType.CITY;
        }
        if (normalized.contains("republic")) {
            return UzRegionType.REPUBLIC;
        }
        return UzRegionType.VILOYAT;
    }

    private static UzDistrictType detectDistrictType(String nameUz, String nameEn) {
        String uz = nameUz.toLowerCase();
        String en = nameEn.toLowerCase();
        if (uz.contains("shahri") || en.contains("city")) {
            return UzDistrictType.SHAHAR;
        }
        return UzDistrictType.TUMAN;
    }

    private static Optional<UzRegion> resolveRegionForDistrictFile(String filename, List<UzRegion> regions) {
        if (filename == null) {
            return Optional.empty();
        }
        String loweredFilename = filename.toLowerCase();
        String baseKey = normalizeToken(loweredFilename)
                .replace("geojson", "")
                .replace("districts", "")
                .replace("district", "")
                .replace("region", "");
        if (baseKey.isBlank()) {
            return Optional.empty();
        }

        List<UzRegion> candidates = regions.stream()
                .filter(region -> matchesRegion(baseKey, region))
                .sorted(Comparator.comparing(UzRegion::getNameEn))
                .toList();
        if (candidates.isEmpty()) {
            return Optional.empty();
        }
        if (candidates.size() == 1) {
            return Optional.of(candidates.getFirst());
        }

        if (loweredFilename.contains("region")) {
            return candidates.stream().filter(r -> r.getType() == UzRegionType.VILOYAT || r.getType() == UzRegionType.REPUBLIC).findFirst();
        }
        return candidates.stream().filter(r -> r.getType() == UzRegionType.CITY).findFirst()
                .or(() -> Optional.of(candidates.getFirst()));
    }

    private static boolean matchesRegion(String baseKey, UzRegion region) {
        String en = normalizeToken(region.getNameEn());
        String uz = normalizeToken(region.getNameUz());
        return en.contains(baseKey) || baseKey.contains(en) || uz.contains(baseKey) || baseKey.contains(uz);
    }

    private static String normalizeToken(String value) {
        return NON_ALNUM.matcher(value.toLowerCase()).replaceAll("");
    }
}
