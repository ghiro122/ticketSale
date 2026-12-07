package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.entity.Booking;
import com.demo.ticketSale.entity.PerformanceSeat;
import com.demo.ticketSale.entity.Ticket;
import com.demo.ticketSale.entity.enums.BookingStatus;
import com.demo.ticketSale.entity.enums.SeatStatus;
import com.demo.ticketSale.entity.enums.TicketStatus;
import com.demo.ticketSale.repository.TicketRepo;
import com.demo.ticketSale.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Operazioni comuni all'annullamento di un biglietto, usate da utente e da admin
@Component
@RequiredArgsConstructor
public class TicketCanceller {

    private final PaymentService paymentService;
    private final TicketRepo ticketRepository;

    // Annulla il biglietto, libera il posto e rimborsa il prezzo pagato
    public void cancel(Ticket ticket) {
        ticket.setStatus(TicketStatus.CANCELLED);
        PerformanceSeat performanceSeat = ticket.getPerformanceSeat();
        performanceSeat.setStatus(SeatStatus.FREE);
        performanceSeat.setLockedBy(null);
        performanceSeat.setLockedUntil(null);
        paymentService.refund(ticket.getBooking().getUser().getId(), ticket.getPrice());
    }

    // Se non restano biglietti validi, anche la prenotazione risulta annullata
    public void closeBookingIfFullyCancelled(Booking booking) {
        if (!ticketRepository.existsByBookingIdAndStatus(booking.getId(), TicketStatus.VALID)) {
            booking.setStatus(BookingStatus.CANCELLED);
        }
    }
}
