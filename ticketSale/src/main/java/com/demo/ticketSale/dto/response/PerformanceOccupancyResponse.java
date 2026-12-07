package com.demo.ticketSale.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class PerformanceOccupancyResponse {

    private final Long performanceId;
    private final String showTitle;
    private final Instant startsAt;
    private final long totalSeats;
    private final long soldSeats;
    private final double occupancyPercent;

    // Usato dalla query JPQL: la percentuale si ricava dai due conteggi
    public PerformanceOccupancyResponse(Long performanceId, String showTitle, Instant startsAt,
                                        Long totalSeats, Long soldSeats) {
        this.performanceId = performanceId;
        this.showTitle = showTitle;
        this.startsAt = startsAt;
        this.totalSeats = totalSeats;
        this.soldSeats = soldSeats;
        this.occupancyPercent = totalSeats == 0 ? 0.0 : Math.round(soldSeats * 1000.0 / totalSeats) / 10.0;
    }
}
