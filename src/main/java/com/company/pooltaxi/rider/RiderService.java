package com.company.pooltaxi.rider;

import com.company.pooltaxi.common.error.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RiderService {
    private final RiderRepository riderRepository;

    public RiderService(RiderRepository riderRepository) {
        this.riderRepository = riderRepository;
    }

    public Rider create(CreateRiderRequest request) {
        Rider rider = new Rider();
        rider.setFullName(request.fullName());
        rider.setPhone(request.phone());
        return riderRepository.save(rider);
    }

    public Rider getById(UUID riderId) {
        return riderRepository.findById(riderId).orElseThrow(() -> new NotFoundException("Rider not found: " + riderId));
    }
}
