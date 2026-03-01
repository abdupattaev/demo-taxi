package com.company.pooltaxi.ride;

import com.company.pooltaxi.common.model.AuditableEntity;
import com.company.pooltaxi.driver.CarType;
import com.company.pooltaxi.location.Lane;
import com.company.pooltaxi.location.UzDistrict;
import com.company.pooltaxi.location.UzRegion;
import com.company.pooltaxi.rider.Rider;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ride_requests")
public class RideRequest extends AuditableEntity {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "rider_id", nullable = false)
    private Rider rider;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lane_id", nullable = false)
    private Lane lane;

    @Column(nullable = false, length = 255)
    private String pickupAddress;

    @ManyToOne
    @JoinColumn(name = "pickup_region_id")
    private UzRegion pickupRegion;

    @ManyToOne
    @JoinColumn(name = "pickup_district_id")
    private UzDistrict pickupDistrict;

    @Column(length = 255)
    private String pickupStreet;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private AddressType pickupAddressType;

    @Column(nullable = false, length = 500)
    private String dropoffAddress;

    @ManyToOne
    @JoinColumn(name = "dropoff_region_id")
    private UzRegion dropoffRegion;

    @ManyToOne
    @JoinColumn(name = "dropoff_district_id")
    private UzDistrict dropoffDistrict;

    @Column(length = 255)
    private String dropoffStreet;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private AddressType dropoffAddressType;

    @Column(nullable = false)
    private Instant desiredDepartureTime;

    @Column(nullable = false)
    private int seats;

    @Column(nullable = false)
    private long fareAmountUzs;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private CarType preferredCarType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RideRequestStatus status;

    public UUID getId() {
        return id;
    }

    public Rider getRider() {
        return rider;
    }

    public void setRider(Rider rider) {
        this.rider = rider;
    }

    public Lane getLane() {
        return lane;
    }

    public void setLane(Lane lane) {
        this.lane = lane;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public UzRegion getPickupRegion() {
        return pickupRegion;
    }

    public void setPickupRegion(UzRegion pickupRegion) {
        this.pickupRegion = pickupRegion;
    }

    public UzDistrict getPickupDistrict() {
        return pickupDistrict;
    }

    public void setPickupDistrict(UzDistrict pickupDistrict) {
        this.pickupDistrict = pickupDistrict;
    }

    public String getPickupStreet() {
        return pickupStreet;
    }

    public void setPickupStreet(String pickupStreet) {
        this.pickupStreet = pickupStreet;
    }

    public AddressType getPickupAddressType() {
        return pickupAddressType;
    }

    public void setPickupAddressType(AddressType pickupAddressType) {
        this.pickupAddressType = pickupAddressType;
    }

    public String getDropoffAddress() {
        return dropoffAddress;
    }

    public void setDropoffAddress(String dropoffAddress) {
        this.dropoffAddress = dropoffAddress;
    }

    public UzRegion getDropoffRegion() {
        return dropoffRegion;
    }

    public void setDropoffRegion(UzRegion dropoffRegion) {
        this.dropoffRegion = dropoffRegion;
    }

    public UzDistrict getDropoffDistrict() {
        return dropoffDistrict;
    }

    public void setDropoffDistrict(UzDistrict dropoffDistrict) {
        this.dropoffDistrict = dropoffDistrict;
    }

    public String getDropoffStreet() {
        return dropoffStreet;
    }

    public void setDropoffStreet(String dropoffStreet) {
        this.dropoffStreet = dropoffStreet;
    }

    public AddressType getDropoffAddressType() {
        return dropoffAddressType;
    }

    public void setDropoffAddressType(AddressType dropoffAddressType) {
        this.dropoffAddressType = dropoffAddressType;
    }

    public Instant getDesiredDepartureTime() {
        return desiredDepartureTime;
    }

    public void setDesiredDepartureTime(Instant desiredDepartureTime) {
        this.desiredDepartureTime = desiredDepartureTime;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public long getFareAmountUzs() {
        return fareAmountUzs;
    }

    public void setFareAmountUzs(long fareAmountUzs) {
        this.fareAmountUzs = fareAmountUzs;
    }

    public CarType getPreferredCarType() {
        return preferredCarType;
    }

    public void setPreferredCarType(CarType preferredCarType) {
        this.preferredCarType = preferredCarType;
    }

    public RideRequestStatus getStatus() {
        return status;
    }

    public void setStatus(RideRequestStatus status) {
        this.status = status;
    }
}
