package com.demo.ticketSale.dto.mapper;

import com.demo.ticketSale.dto.response.TicketResponse;
import com.demo.ticketSale.entity.Performance;
import com.demo.ticketSale.entity.PerformanceSeat;
import com.demo.ticketSale.entity.Ticket;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    public TicketResponse toResponse(Ticket ticket) {
        PerformanceSeat performanceSeat = ticket.getPerformanceSeat();
        Performance performance = performanceSeat.getPerformance();
        return TicketResponse.builder()
                .id(ticket.getId())
                .code(ticket.getCode())
                .bookingId(ticket.getBooking().getId())
                .performanceId(performance.getId())
                .showTitle(performance.getShow().getTitle())
                .hallName(performance.getHall().getName())
                .startsAt(performance.getStartsAt())
                .row(performanceSeat.getSeat().getRowLabel())
                .number(performanceSeat.getSeat().getSeatNumber())
                .price(ticket.getPrice())
                .status(ticket.getStatus())
                .build();
    }
}
