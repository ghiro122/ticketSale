package com.demo.ticketSale.service.impl;


import com.demo.ticketSale.dto.mapper.TicketMapper;
import com.demo.ticketSale.dto.response.TicketResponse;
import com.demo.ticketSale.entity.Ticket;
import com.demo.ticketSale.entity.enums.TicketStatus;
import com.demo.ticketSale.exception.BusinessRuleException;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.repository.TicketRepo;
import com.demo.ticketSale.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketServiceImpl implements TicketService {

    private static final Duration CANCELLATION_DEADLINE = Duration.ofHours(24);

    private final TicketRepo ticketRepository;
    private final TicketMapper ticketMapper;
    private final TicketCanceller ticketCanceller;

    @Override
    public List<TicketResponse> listTickets(Long userId) {
        return ticketRepository.findDetailedByUserId(userId).stream()
                .map(ticketMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public TicketResponse cancelTicket(Long userId, Long ticketId) {
        // Il filtro per utente fa sì che il biglietto di un altro risulti inesistente
        Ticket ticket = ticketRepository.findDetailedByIdAndUserId(ticketId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        if (ticket.getStatus() != TicketStatus.VALID) {
            throw new BusinessRuleException("Ticket is already cancelled");
        }
        Instant deadline = ticket.getPerformanceSeat().getPerformance().getStartsAt().minus(CANCELLATION_DEADLINE);
        if (Instant.now().isAfter(deadline)) {
            throw new BusinessRuleException("Tickets can be cancelled until 24 hours before the performance");
        }
        ticketCanceller.cancel(ticket);
        ticketCanceller.closeBookingIfFullyCancelled(ticket.getBooking());
        return ticketMapper.toResponse(ticket);
    }
}
