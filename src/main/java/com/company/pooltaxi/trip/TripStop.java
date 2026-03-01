package com.company.pooltaxi.trip;

import com.company.pooltaxi.ride.RideRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "trip_stops", uniqueConstraints = {
        @UniqueConstraint(name = "uk_trip_stop_ride_request", columnNames = "ride_request_id")
})
public class TripStop {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ride_request_id", nullable = false)
    private RideRequest rideRequest;

    @Column
    private Integer pickupOrder;

    @Column
    private Integer dropoffOrder;

    @Column(nullable = false)
    private int seats;

    public UUID getId() {
        return id;
    }

    public Trip getTrip() {
        return trip;
    }

    public void setTrip(Trip trip) {
        this.trip = trip;
    }

    public RideRequest getRideRequest() {
        return rideRequest;
    }

    public void setRideRequest(RideRequest rideRequest) {
        this.rideRequest = rideRequest;
    }

    public Integer getPickupOrder() {
        return pickupOrder;
    }

    public void setPickupOrder(Integer pickupOrder) {
        this.pickupOrder = pickupOrder;
    }

    public Integer getDropoffOrder() {
        return dropoffOrder;
    }

    public void setDropoffOrder(Integer dropoffOrder) {
        this.dropoffOrder = dropoffOrder;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }
}
