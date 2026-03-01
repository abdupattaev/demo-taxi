package com.company.pooltaxi.location;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cities")
public class CityController {
    private final CityService cityService;

    public CityController(CityService cityService) {
        this.cityService = cityService;
    }

    @PostMapping
    public CityResponse create(@Valid @RequestBody CreateCityRequest request) {
        return CityResponse.from(cityService.create(request));
    }

    @GetMapping
    public List<CityResponse> list() {
        return cityService.list().stream().map(CityResponse::from).toList();
    }
}
