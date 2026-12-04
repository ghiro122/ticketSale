package com.demo.ticketSale.dto.mapper;

import com.demo.ticketSale.dto.response.BookingResponse;
import com.demo.ticketSale.entity.Booking;
import com.demo.ticketSale.entity.Ticket;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BookingMapper {

    private final TicketMapper ticketMapper;

    public BookingResponse toResponse(Booking booking, List<Ticket> tickets) {
        return BookingResponse.builder()
                .id(booking.getId())
                .status(booking.getStatus())
                .totalAmount(booking.getTotalAmount())
                .createdAt(booking.getCreatedAt())
                .tickets(tickets.stream().map(ticketMapper::toResponse).toList())
                .build();
    }

    // mappa piu' booking in una volta. i ticket dei booking sono caricati
    public List<BookingResponse> toResponses(List<Booking> bookings, List<Ticket> tickets) {
        Map<Long, List<Ticket>> ticketsByBooking = tickets.stream()
                .collect(Collectors.groupingBy(ticket -> ticket.getBooking().getId()));
        return bookings.stream()
                .map(booking -> toResponse(booking, ticketsByBooking.getOrDefault(booking.getId(), List.of())))
                .toList();
    }
}
