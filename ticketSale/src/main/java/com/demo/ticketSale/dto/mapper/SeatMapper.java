package com.demo.ticketSale.dto.mapper;

import com.demo.ticketSale.dto.response.HallSeatResponse;
import com.demo.ticketSale.dto.response.LockResponse;
import com.demo.ticketSale.dto.response.SeatResponse;
import com.demo.ticketSale.entity.PerformanceSeat;
import com.demo.ticketSale.entity.Seat;
import com.demo.ticketSale.entity.enums.SeatStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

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

    public LockResponse toLockResponse(List<PerformanceSeat> seats, Instant lockedUntil, Instant now) {
        return LockResponse.builder()
                .seats(seats.stream().map(seat -> toResponse(seat, now)).toList())
                .lockedUntil(lockedUntil)
                .build();
    }

    private SeatStatus effectiveStatus(PerformanceSeat performanceSeat, Instant now) {
        boolean expiredLock = performanceSeat.getStatus() == SeatStatus.LOCKED
                && !performanceSeat.getLockedUntil().isAfter(now);
        return expiredLock ? SeatStatus.FREE : performanceSeat.getStatus();
    }

    // Mappa un posto fisico per la vista admin della sala
    public HallSeatResponse toHallSeatResponse(Seat seat) {
        return HallSeatResponse.builder()
                .id(seat.getId())
                .row(seat.getRowLabel())
                .number(seat.getSeatNumber())
                .accessible(seat.isAccessible())
                .enabled(seat.isEnabled())
                .build();
    }
}
