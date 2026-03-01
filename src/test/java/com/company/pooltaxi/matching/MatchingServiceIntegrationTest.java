package com.company.pooltaxi.matching;

import com.company.pooltaxi.common.error.ConflictException;
import com.company.pooltaxi.driver.CarType;
import com.company.pooltaxi.driver.CreateDriverRequest;
import com.company.pooltaxi.driver.DriverService;
import com.company.pooltaxi.location.City;
import com.company.pooltaxi.location.CityRepository;
import com.company.pooltaxi.location.CreateLaneRequest;
import com.company.pooltaxi.location.Lane;
import com.company.pooltaxi.location.LaneService;
import com.company.pooltaxi.ride.CreateRideRequestRequest;
import com.company.pooltaxi.ride.RideRequest;
import com.company.pooltaxi.ride.RideRequestRepository;
import com.company.pooltaxi.ride.RideRequestResponse;
import com.company.pooltaxi.ride.RideRequestService;
import com.company.pooltaxi.ride.RideRequestStatus;
import com.company.pooltaxi.rider.CreateRiderRequest;
import com.company.pooltaxi.rider.Rider;
import com.company.pooltaxi.rider.RiderService;
import com.company.pooltaxi.trip.Trip;
import com.company.pooltaxi.trip.TripRepository;
import com.company.pooltaxi.trip.TripStatus;
import com.company.pooltaxi.trip.TripStopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class MatchingServiceIntegrationTest {

    @Autowired
    private RideRequestService rideRequestService;
    @Autowired
    private RiderService riderService;
    @Autowired
    private LaneService laneService;
    @Autowired
    private DriverService driverService;
    @Autowired
    private TripRepository tripRepository;
    @Autowired
    private RideRequestRepository rideRequestRepository;
    @Autowired
    private TripStopRepository tripStopRepository;
    @Autowired
    private CityRepository cityRepository;

    private Lane lane;
    private UUID sedanDriverId;
    private UUID vanDriverId;

    @BeforeEach
    void setUp() {
        City from = cityRepository.save(makeCity("Andijan"));
        City to = cityRepository.save(makeCity("Tashkent"));
        lane = laneService.create(new CreateLaneRequest(from.getId(), to.getId()));

        sedanDriverId = driverService.create(new CreateDriverRequest("Driver Sedan", "111", true, 6, CarType.SEDAN)).getId();
        vanDriverId = driverService.create(new CreateDriverRequest("Driver Van", "222", true, 6, CarType.VAN)).getId();
        driverService.setLanes(sedanDriverId, List.of(lane.getId()));
        driverService.setLanes(vanDriverId, List.of(lane.getId()));
    }

    @Test
    void requestIsVisibleToDriversAsPending() {
        RideRequestResponse request = createRideRequest(1, Instant.now().plus(2, ChronoUnit.DAYS), null);

        assertThat(request.status()).isEqualTo(RideRequestStatus.PENDING_POOL);
        assertThat(request.tripId()).isNull();
        assertThat(driverService.listOpenRideRequests(sedanDriverId))
                .extracting(open -> open.rideRequestId())
                .contains(request.rideRequestId());
        assertThat(driverService.listOpenRideRequests(vanDriverId))
                .extracting(open -> open.rideRequestId())
                .contains(request.rideRequestId());
    }

    @Test
    void firstDriverToAcceptGetsTheRequest() {
        RideRequestResponse request = createRideRequest(1, Instant.now().plus(2, ChronoUnit.DAYS), null);

        RideRequestResponse accepted = driverService.acceptRideRequest(sedanDriverId, request.rideRequestId());
        assertThat(accepted.status()).isEqualTo(RideRequestStatus.ASSIGNED_TO_TRIP);

        assertThatThrownBy(() -> driverService.acceptRideRequest(vanDriverId, request.rideRequestId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already taken");
    }

    @Test
    void preferredCarTypeFiltersAndEnforcesAcceptance() {
        RideRequestResponse request = createRideRequest(1, Instant.now().plus(2, ChronoUnit.DAYS), CarType.VAN);

        assertThat(driverService.listOpenRideRequests(sedanDriverId))
                .extracting(open -> open.rideRequestId())
                .doesNotContain(request.rideRequestId());
        assertThat(driverService.listOpenRideRequests(vanDriverId))
                .extracting(open -> open.rideRequestId())
                .contains(request.rideRequestId());

        assertThatThrownBy(() -> driverService.acceptRideRequest(sedanDriverId, request.rideRequestId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("different car type");

        RideRequestResponse acceptedByVan = driverService.acceptRideRequest(vanDriverId, request.rideRequestId());
        assertThat(acceptedByVan.status()).isEqualTo(RideRequestStatus.ASSIGNED_TO_TRIP);
    }

    @Test
    void thirdAcceptedRequestConfirmsDriverTrip() {
        Instant departure = Instant.now().plus(2, ChronoUnit.DAYS);
        RideRequestResponse r1 = createRideRequest(1, departure, null);
        RideRequestResponse r2 = createRideRequest(1, departure.plus(10, ChronoUnit.MINUTES), null);
        RideRequestResponse r3 = createRideRequest(1, departure.plus(20, ChronoUnit.MINUTES), null);

        RideRequestResponse a1 = driverService.acceptRideRequest(sedanDriverId, r1.rideRequestId());
        RideRequestResponse a2 = driverService.acceptRideRequest(sedanDriverId, r2.rideRequestId());
        RideRequestResponse a3 = driverService.acceptRideRequest(sedanDriverId, r3.rideRequestId());

        assertThat(a1.tripId()).isNotNull();
        assertThat(a2.tripId()).isEqualTo(a1.tripId());
        assertThat(a3.tripId()).isEqualTo(a1.tripId());
        assertThat(a3.status()).isEqualTo(RideRequestStatus.CONFIRMED);

        Trip trip = tripRepository.findById(a1.tripId()).orElseThrow();
        assertThat(trip.getStatus()).isEqualTo(TripStatus.CONFIRMED);
        assertThat(trip.getDriver()).isNotNull();
        assertThat(trip.getDriver().getId()).isEqualTo(sedanDriverId);

        List<RideRequest> requests = rideRequestRepository.findAllById(List.of(r1.rideRequestId(), r2.rideRequestId(), r3.rideRequestId()));
        assertThat(requests).allMatch(rr -> rr.getStatus() == RideRequestStatus.CONFIRMED);
        assertThat(tripStopRepository.sumSeatsByTripId(trip.getId())).isEqualTo(3);
    }

    private RideRequestResponse createRideRequest(int seats, Instant departure, CarType preferredCarType) {
        Rider rider = riderService.create(new CreateRiderRequest("Rider-" + UUID.randomUUID(), "999"));
        return rideRequestService.createRideRequest(new CreateRideRequestRequest(
                rider.getId(),
                lane.getId(),
                lane.getFromCity().getId(),
                lane.getToCity().getId(),
                "Pickup",
                null,
                null,
                null,
                null,
                "Dropoff",
                null,
                null,
                null,
                null,
                departure,
                seats,
                preferredCarType
        ));
    }

    private City makeCity(String name) {
        City city = new City();
        city.setName(name);
        city.setCountry("UZ");
        city.setState("Region");
        city.setActive(true);
        return city;
    }
}
