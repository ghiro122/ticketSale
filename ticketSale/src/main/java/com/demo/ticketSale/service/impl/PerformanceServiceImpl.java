package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.dto.mapper.PerformanceMapper;
import com.demo.ticketSale.dto.request.PerformanceRequest;
import com.demo.ticketSale.dto.response.PerformanceResponse;
import com.demo.ticketSale.entity.Hall;
import com.demo.ticketSale.entity.Performance;
import com.demo.ticketSale.entity.TheatreShow;
import com.demo.ticketSale.entity.enums.PerformanceStatus;
import com.demo.ticketSale.exception.BusinessRuleException;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.repository.*;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.security.TheatreAccessGuard;
import com.demo.ticketSale.service.PerformanceService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PerformanceServiceImpl implements PerformanceService {

    private final PerformanceRepo performanceRepository;
    private final TheatreShowRepo showRepository;
    private final HallRepo hallRepository;
    private final PerformanceSeatRepo performanceSeatRepository;
    private final TicketRepo ticketRepository;
    private final TheatreAccessGuard accessGuard;
    private final PerformanceMapper performanceMapper;

    @Override
    public List<PerformanceResponse> listPerformances(AuthenticatedUser admin) {
        Long theatreId = accessGuard.requireTheatreId(admin);
        return performanceRepository.findByTheatreId(theatreId).stream()
                .map(performanceMapper::toResponse)
                .toList();
    }

    @Override
    public PerformanceResponse getPerformance(AuthenticatedUser admin, Long performanceId) {
        Long theatreId = accessGuard.requireTheatreId(admin);
        return performanceMapper.toResponse(findPerformance(theatreId, performanceId));
    }

    @Override
    @Transactional
    public PerformanceResponse createPerformance(AuthenticatedUser admin, PerformanceRequest request) {
        Long theatreId = accessGuard.requireTheatreId(admin);
        // Sala e spettacolo sono cercati entrambi nel teatro dell'admin: così appartengono allo stesso teatro
        TheatreShow show = findShow(theatreId, request.getShowId());
        Hall hall = findHall(theatreId, request.getHallId());

        Performance performance = new Performance();
        performance.setShow(show);
        performance.setHall(hall);
        performance.setStartsAt(request.getStartsAt());
        performance.setBasePrice(request.getBasePrice());
        performanceRepository.save(performance);

        int seats = performanceSeatRepository.createForPerformance(performance.getId(), hall.getId());
        if (seats == 0) {
            // L'eccezione annulla la transazione: la replica appena salvata non resta nel database
            throw new BusinessRuleException("Hall has no enabled seats");
        }
        return performanceMapper.toResponse(performance);
    }

    @Override
    @Transactional
    public PerformanceResponse updatePerformance(AuthenticatedUser admin, Long performanceId,
                                                 PerformanceRequest request) {
        Long theatreId = accessGuard.requireTheatreId(admin);
        Performance performance = findPerformance(theatreId, performanceId);
        assertEditable(performance);
        if (!performance.getHall().getId().equals(request.getHallId())) {
            throw new BusinessRuleException("The hall of a performance cannot be changed");
        }
        performance.setShow(findShow(theatreId, request.getShowId()));
        performance.setStartsAt(request.getStartsAt());
        performance.setBasePrice(request.getBasePrice());
        return performanceMapper.toResponse(performance);
    }

    @Override
    @Transactional
    public void deletePerformance(AuthenticatedUser admin, Long performanceId) {
        Long theatreId = accessGuard.requireTheatreId(admin);
        Performance performance = findPerformance(theatreId, performanceId);
        if (ticketRepository.existsByPerformanceSeatPerformanceId(performanceId)) {
            throw new BusinessRuleException("Performance has tickets: cancel it instead of deleting it");
        }
        performanceSeatRepository.deleteByPerformanceId(performanceId);
        performanceRepository.delete(performance);
    }

    // Una replica annullata o già iniziata non si modifica più
    private void assertEditable(Performance performance) {
        if (performance.getStatus() == PerformanceStatus.CANCELLED) {
            throw new BusinessRuleException("A cancelled performance cannot be modified");
        }
        if (!performance.getStartsAt().isAfter(Instant.now())) {
            throw new BusinessRuleException("A performance that has already started cannot be modified");
        }
    }

    private Performance findPerformance(Long theatreId, Long performanceId) {
        return performanceRepository.findByIdAndShowTheatreId(performanceId, theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Performance not found"));
    }

    private TheatreShow findShow(Long theatreId, Long showId) {
        return showRepository.findByIdAndTheatreId(showId, theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));
    }

    private Hall findHall(Long theatreId, Long hallId) {
        return hallRepository.findByIdAndTheatreId(hallId, theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Hall not found"));
    }

}
