package com.company.pooltaxi.ride;

import com.company.pooltaxi.common.error.ConflictException;
import com.company.pooltaxi.common.error.NotFoundException;
import com.company.pooltaxi.common.error.ValidationException;
import com.company.pooltaxi.common.time.ClockProvider;
import com.company.pooltaxi.location.Lane;
import com.company.pooltaxi.location.LaneService;
import com.company.pooltaxi.location.UzDistrict;
import com.company.pooltaxi.location.UzRegion;
import com.company.pooltaxi.location.UzbekistanLocationService;
import com.company.pooltaxi.rider.Rider;
import com.company.pooltaxi.rider.RiderService;
import com.company.pooltaxi.trip.TripStop;
import com.company.pooltaxi.trip.TripStopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class RideRequestService {
    private final RideRequestRepository rideRequestRepository;
    private final LaneService laneService;
    private final RiderService riderService;
    private final TripStopRepository tripStopRepository;
    private final ClockProvider clockProvider;
    private final UzbekistanLocationService uzbekistanLocationService;
    private final FarePolicyService farePolicyService;

    public RideRequestService(RideRequestRepository rideRequestRepository,
                              LaneService laneService,
                              RiderService riderService,
                              TripStopRepository tripStopRepository,
                              ClockProvider clockProvider,
                              UzbekistanLocationService uzbekistanLocationService,
                              FarePolicyService farePolicyService) {
        this.rideRequestRepository = rideRequestRepository;
        this.laneService = laneService;
        this.riderService = riderService;
        this.tripStopRepository = tripStopRepository;
        this.clockProvider = clockProvider;
        this.uzbekistanLocationService = uzbekistanLocationService;
        this.farePolicyService = farePolicyService;
    }

    @Transactional
    public RideRequestResponse createRideRequest(CreateRideRequestRequest request) {
        if (request.desiredDepartureTime().isBefore(clockProvider.now())) {
            throw new ValidationException("desiredDepartureTime must be in the future");
        }

        Lane lane = resolveLane(request);
        Rider rider = riderService.getById(request.riderId());

        UzRegion pickupRegion = resolveRegion(request.pickupRegionId());
        UzDistrict pickupDistrict = resolveDistrict(request.pickupDistrictId());
        UzRegion dropoffRegion = resolveRegion(request.dropoffRegionId());
        UzDistrict dropoffDistrict = resolveDistrict(request.dropoffDistrictId());
        validateStructuredAddress("pickup", request.pickupRegionId(), request.pickupDistrictId(), request.pickupStreet(), request.pickupAddressType());
        validateStructuredAddress("dropoff", request.dropoffRegionId(), request.dropoffDistrictId(), request.dropoffStreet(), request.dropoffAddressType());
        uzbekistanLocationService.validateDistrictBelongsToRegion(request.pickupRegionId(), request.pickupDistrictId(), "pickup");
        uzbekistanLocationService.validateDistrictBelongsToRegion(request.dropoffRegionId(), request.dropoffDistrictId(), "dropoff");

        RideRequest rideRequest = new RideRequest();
        rideRequest.setRider(rider);
        rideRequest.setLane(lane);
        rideRequest.setPickupAddress(request.pickupAddress());
        rideRequest.setPickupRegion(pickupRegion);
        rideRequest.setPickupDistrict(pickupDistrict);
        rideRequest.setPickupStreet(normalizeStreet(request.pickupStreet()));
        rideRequest.setPickupAddressType(resolveAddressType(request.pickupAddressType()));
        rideRequest.setDropoffAddress(request.dropoffAddress());
        rideRequest.setDropoffRegion(dropoffRegion);
        rideRequest.setDropoffDistrict(dropoffDistrict);
        rideRequest.setDropoffStreet(normalizeStreet(request.dropoffStreet()));
        rideRequest.setDropoffAddressType(resolveAddressType(request.dropoffAddressType()));
        rideRequest.setDesiredDepartureTime(request.desiredDepartureTime());
        rideRequest.setSeats(request.seats());
        rideRequest.setFareAmountUzs(farePolicyService.calculateFareAmountUzs(lane, request.seats()));
        rideRequest.setPreferredCarType(request.preferredCarType());
        rideRequest.setStatus(RideRequestStatus.PENDING_POOL);

        RideRequest saved = rideRequestRepository.save(rideRequest);
        return new RideRequestResponse(saved.getId(), saved.getStatus(), null, saved.getFareAmountUzs());
    }

    private Lane resolveLane(CreateRideRequestRequest request) {
        if (request.laneId() != null) {
            return laneService.getById(request.laneId());
        }
        if (request.fromCityId() == null || request.toCityId() == null) {
            throw new ValidationException("Provide laneId or both fromCityId and toCityId");
        }
        return laneService.getByCities(request.fromCityId(), request.toCityId());
    }

    public RideRequestDetailsResponse get(UUID rideRequestId) {
        RideRequest request = rideRequestRepository.findById(rideRequestId)
                .orElseThrow(() -> new NotFoundException("Ride request not found: " + rideRequestId));
        Optional<TripStop> stop = tripStopRepository.findByRideRequestId(request.getId());
        return new RideRequestDetailsResponse(
                request.getId(),
                request.getRider().getId(),
                request.getLane().getId(),
                request.getPickupAddress(),
                request.getPickupRegion() == null ? null : request.getPickupRegion().getId(),
                request.getPickupDistrict() == null ? null : request.getPickupDistrict().getId(),
                request.getPickupStreet(),
                request.getPickupAddressType(),
                request.getDropoffAddress(),
                request.getDropoffRegion() == null ? null : request.getDropoffRegion().getId(),
                request.getDropoffDistrict() == null ? null : request.getDropoffDistrict().getId(),
                request.getDropoffStreet(),
                request.getDropoffAddressType(),
                request.getDesiredDepartureTime(),
                request.getSeats(),
                request.getFareAmountUzs(),
                request.getPreferredCarType(),
                request.getStatus(),
                stop.map(s -> s.getTrip().getId()).orElse(null)
        );
    }

    public RiderRequestsSummaryResponse getRiderRequestsSummary(UUID riderId) {
        riderService.getById(riderId);
        List<RideRequest> requests = rideRequestRepository.findAllByRiderIdOrderByCreatedAtDesc(riderId);
        Map<UUID, UUID> requestToTrip = getTripIdMap(requests);

        List<RiderRequestItemResponse> items = requests.stream()
                .map(request -> new RiderRequestItemResponse(
                        request.getId(),
                        request.getLane().getFromCity().getName(),
                        request.getLane().getToCity().getName(),
                        request.getPickupAddress(),
                        request.getDropoffAddress(),
                        request.getDesiredDepartureTime(),
                        request.getSeats(),
                        request.getFareAmountUzs(),
                        request.getStatus(),
                        requestToTrip.get(request.getId())
                ))
                .toList();

        long totalQuotedAmountUzs = requests.stream().mapToLong(RideRequest::getFareAmountUzs).sum();
        long totalCompletedAmountUzs = requests.stream()
                .filter(request -> request.getStatus() == RideRequestStatus.COMPLETED)
                .mapToLong(RideRequest::getFareAmountUzs)
                .sum();

        return new RiderRequestsSummaryResponse(
                riderId,
                requests.size(),
                totalQuotedAmountUzs,
                totalCompletedAmountUzs,
                items
        );
    }

    @Transactional
    public RideRequestResponse cancel(UUID rideRequestId, UUID riderId) {
        RideRequest request = rideRequestRepository.findByIdForUpdate(rideRequestId)
                .orElseThrow(() -> new NotFoundException("Ride request not found: " + rideRequestId));

        if (!request.getRider().getId().equals(riderId)) {
            throw new ConflictException("Rider does not own this request");
        }

        if (request.getStatus() == RideRequestStatus.PENDING_POOL || request.getStatus() == RideRequestStatus.ASSIGNED_TO_TRIP) {
            request.setStatus(RideRequestStatus.CANCELLED);
            rideRequestRepository.save(request);
            tripStopRepository.deleteByRideRequestId(request.getId());
            return new RideRequestResponse(request.getId(), request.getStatus(), null, request.getFareAmountUzs());
        }

        throw new ConflictException("Cancellation not allowed after confirmation");
    }

    private UzRegion resolveRegion(UUID regionId) {
        if (regionId == null) {
            return null;
        }
        return uzbekistanLocationService.getRegionById(regionId);
    }

    private UzDistrict resolveDistrict(UUID districtId) {
        if (districtId == null) {
            return null;
        }
        return uzbekistanLocationService.getDistrictById(districtId);
    }

    private static String normalizeStreet(String street) {
        if (street == null) {
            return null;
        }
        String normalized = street.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private static AddressType resolveAddressType(AddressType addressType) {
        return addressType == null ? AddressType.STREET : addressType;
    }

    private static void validateStructuredAddress(String prefix,
                                                  UUID regionId,
                                                  UUID districtId,
                                                  String street,
                                                  AddressType type) {
        boolean provided = regionId != null || districtId != null || street != null || type != null;
        if (!provided) {
            return;
        }
        if (regionId == null) {
            throw new ValidationException(prefix + "RegionId is required when structured address is used");
        }
        String normalizedStreet = normalizeStreet(street);
        if (normalizedStreet == null) {
            throw new ValidationException(prefix + "Street is required when structured address is used");
        }
        if (districtId == null && type == AddressType.MAHALLA) {
            throw new ValidationException(prefix + "DistrictId is required for mahalla address type");
        }
    }

    private Map<UUID, UUID> getTripIdMap(List<RideRequest> requests) {
        List<UUID> requestIds = requests.stream().map(RideRequest::getId).toList();
        List<TripStop> stops = requestIds.isEmpty() ? List.of() : tripStopRepository.findAllByRideRequestIdIn(requestIds);
        Map<UUID, UUID> result = new HashMap<>();
        for (TripStop stop : stops) {
            result.put(stop.getRideRequest().getId(), stop.getTrip().getId());
        }
        return result;
    }
}
