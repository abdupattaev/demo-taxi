package com.company.pooltaxi.trip;

import com.company.pooltaxi.common.model.AuditableEntity;
import com.company.pooltaxi.driver.Driver;
import com.company.pooltaxi.location.Lane;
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
@Table(name = "trips")
public class Trip extends AuditableEntity {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lane_id", nullable = false)
    private Lane lane;

    @ManyToOne
    @JoinColumn(name = "driver_id")
    private Driver driver;

    @Column(nullable = false)
    private Instant departureTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TripStatus status;

    @Column(nullable = false)
    private int capacitySeats;

    @Column(nullable = false)
    private int minToConfirmSeats;

    @Column(nullable = false)
    private int maxSeats;

    public UUID getId() {
        return id;
    }

    public Lane getLane() {
        return lane;
    }

    public void setLane(Lane lane) {
        this.lane = lane;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public Instant getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(Instant departureTime) {
        this.departureTime = departureTime;
    }

    public TripStatus getStatus() {
        return status;
    }

    public void setStatus(TripStatus status) {
        this.status = status;
    }

    public int getCapacitySeats() {
        return capacitySeats;
    }

    public void setCapacitySeats(int capacitySeats) {
        this.capacitySeats = capacitySeats;
    }

    public int getMinToConfirmSeats() {
        return minToConfirmSeats;
    }

    public void setMinToConfirmSeats(int minToConfirmSeats) {
        this.minToConfirmSeats = minToConfirmSeats;
    }

    public int getMaxSeats() {
        return maxSeats;
    }

    public void setMaxSeats(int maxSeats) {
        this.maxSeats = maxSeats;
    }
}
