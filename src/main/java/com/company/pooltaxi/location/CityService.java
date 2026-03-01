package com.company.pooltaxi.location;

import com.company.pooltaxi.common.error.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CityService {
    private final CityRepository cityRepository;

    public CityService(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    public City create(CreateCityRequest request) {
        City city = new City();
        city.setName(request.name());
        city.setState(request.state());
        city.setCountry(request.country());
        city.setActive(request.active());
        return cityRepository.save(city);
    }

    public List<City> list() {
        return cityRepository.findAll();
    }

    public City getById(UUID id) {
        return cityRepository.findById(id).orElseThrow(() -> new NotFoundException("City not found: " + id));
    }
}
