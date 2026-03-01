package com.company.pooltaxi.ride;

import com.company.pooltaxi.location.Lane;
import org.springframework.stereotype.Service;

@Service
public class FarePolicyService {
    private static final long DEFAULT_PER_SEAT_UZS = 90000L;
    private static final long ANDIJON_TOSHKENT_PER_SEAT_UZS = 150000L;

    public long calculateFareAmountUzs(Lane lane, int seats) {
        String from = lane.getFromCity().getName().toLowerCase();
        String to = lane.getToCity().getName().toLowerCase();
        long perSeat = isAndijonToshkentLane(from, to) ? ANDIJON_TOSHKENT_PER_SEAT_UZS : DEFAULT_PER_SEAT_UZS;
        return perSeat * seats;
    }

    private static boolean isAndijonToshkentLane(String from, String to) {
        return (from.contains("andijan") && to.contains("tashkent"))
                || (from.contains("andijon") && to.contains("toshkent"))
                || (from.contains("tashkent") && to.contains("andijan"))
                || (from.contains("toshkent") && to.contains("andijon"));
    }
}
