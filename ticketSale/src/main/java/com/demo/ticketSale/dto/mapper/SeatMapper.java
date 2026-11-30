package com.demo.ticketSale.dto.mapper;

import com.demo.ticketSale.dto.SeatResponse;
import com.demo.ticketSale.entity.PerformanceSeat;
import com.demo.ticketSale.entity.enums.SeatStatus;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class SeatMapper {

    // mappa i performance seat per la map dei seat pubblici.
    // un lock che e'scaduto viene mostrato come FREE
    public SeatResponse toResponse(PerformanceSeat performanceSeat, Instant now) {
        return SeatResponse.builder()
                .seatId(performanceSeat.getSeat().getId())
                .row(performanceSeat.getSeat().getRowLabel())
                .number(performanceSeat.getSeat().getSeatNumber())
                .accessible(performanceSeat.getSeat().isAccessible())
                .status(effectiveStatus(performanceSeat, now))
                .build();
    }

    private SeatStatus effectiveStatus(PerformanceSeat performanceSeat, Instant now) {
        boolean expiredLock = performanceSeat.getStatus() == SeatStatus.LOCKED
                && !performanceSeat.getLockedUntil().isAfter(now);
        return expiredLock ? SeatStatus.FREE : performanceSeat.getStatus();
    }
}
