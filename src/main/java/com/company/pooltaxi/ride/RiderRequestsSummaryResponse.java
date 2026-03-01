package com.company.pooltaxi.ride;

import java.util.List;
import java.util.UUID;

public record RiderRequestsSummaryResponse(
        UUID riderId,
        int totalRequests,
        long totalQuotedAmountUzs,
        long totalCompletedAmountUzs,
        List<RiderRequestItemResponse> requests
) {
}
