package com.demo.ticketSale.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
public class DashboardResponse {

    private final BigDecimal revenue;
    private final List<PerformanceOccupancyResponse> occupancy;
    // Ultimi 30 giorni, senza buchi
    private final List<DailySalesResponse> dailySales;
    private final List<ShowRatingResponse> showRatings;
}
