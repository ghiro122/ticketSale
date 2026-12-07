package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.dto.mapper.PerformanceMapper;
import com.demo.ticketSale.dto.response.PerformanceResponse;
import com.demo.ticketSale.entity.Performance;
import com.demo.ticketSale.entity.Ticket;
import com.demo.ticketSale.entity.enums.PerformanceStatus;
import com.demo.ticketSale.entity.enums.TicketStatus;
import com.demo.ticketSale.exception.BusinessRuleException;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.repository.PerformanceRepo;
import com.demo.ticketSale.repository.TicketRepo;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.security.TheatreAccessGuard;
import com.demo.ticketSale.service.PerformanceCancellationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PerformanceCancellationServiceImpl implements PerformanceCancellationService {

    private final TheatreAccessGuard theatreAccessGuard;
    private final PerformanceRepo performanceRepository;
    private final TicketRepo ticketRepository;
    private final TicketCanceller ticketCanceller;
    private final PerformanceMapper performanceMapper;

    @Override
    public PerformanceResponse cancel(AuthenticatedUser admin, Long performanceId) {
        Long theatreId = theatreAccessGuard.requireTheatreId(admin);
        Performance performance = performanceRepository.findByIdAndShowTheatreId(performanceId, theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Performance not found"));
        if (performance.getStatus() == PerformanceStatus.CANCELLED) {
            throw new BusinessRuleException("Performance is already cancelled");
        }
        if (!performance.getStartsAt().isAfter(Instant.now())) {
            throw new BusinessRuleException("Performance has already started");
        }
        performance.setStatus(PerformanceStatus.CANCELLED);

        List<Ticket> tickets = ticketRepository.findDetailedByPerformanceIdAndStatus(performanceId, TicketStatus.VALID);
        tickets.forEach(ticketCanceller::cancel);
        // Una verifica per prenotazione, non per biglietto
        tickets.stream().map(Ticket::getBooking).distinct().forEach(ticketCanceller::closeBookingIfFullyCancelled);
        return performanceMapper.toResponse(performance);
    }
}
