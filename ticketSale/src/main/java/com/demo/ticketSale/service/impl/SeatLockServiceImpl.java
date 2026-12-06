package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.config.AppProperties;
import com.demo.ticketSale.dto.mapper.SeatMapper;
import com.demo.ticketSale.dto.response.LockResponse;
import com.demo.ticketSale.entity.AppUser;
import com.demo.ticketSale.entity.Performance;
import com.demo.ticketSale.entity.PerformanceSeat;
import com.demo.ticketSale.entity.enums.PerformanceStatus;
import com.demo.ticketSale.entity.enums.SeatStatus;
import com.demo.ticketSale.exception.BusinessRuleException;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.exception.SeatUnavailableException;
import com.demo.ticketSale.repository.AppUserRepo;
import com.demo.ticketSale.repository.PerformanceRepo;
import com.demo.ticketSale.repository.PerformanceSeatRepo;
import com.demo.ticketSale.service.SeatLockService;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class SeatLockServiceImpl implements SeatLockService {

    private static final int MAX_SEATS_PER_REQUEST = 6;

    private final PerformanceRepo performanceRepository;
    private final PerformanceSeatRepo performanceSeatRepository;
    private final AppUserRepo userRepository;
    private final SeatMapper seatMapper;
    private final AppProperties properties;

    @Override
    public LockResponse lockSeats(Long performanceId, Collection<Long> seatIds, Long userId) {
        Instant now = Instant.now();
        // Tolgo i doppioni: il confronto con i posti trovati deve essere corretto
        Set<Long> requestedIds = new LinkedHashSet<>(seatIds);
        if (requestedIds.isEmpty() || requestedIds.size() > MAX_SEATS_PER_REQUEST) {
            throw new BusinessRuleException("You can lock between 1 and " + MAX_SEATS_PER_REQUEST + " seats at a time");
        }
        Performance performance = performanceRepository.findById(performanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Performance not found"));
        if (performance.getStatus() != PerformanceStatus.SCHEDULED || !performance.getStartsAt().isAfter(now)) {
            throw new BusinessRuleException("Performance is not open for booking");
        }

        List<PerformanceSeat> seats = performanceSeatRepository.findByPerformanceIdAndSeatIds(performanceId, requestedIds);
        if (seats.size() != requestedIds.size()) {
            throw new ResourceNotFoundException("Some seats do not belong to this performance");
        }
        // Prima controllo tutti i posti, poi li modifico: o si bloccano tutti o nessuno
        seats.forEach(seat -> assertAvailableFor(seat, userId, now));

        Instant lockedUntil = now.plus(Duration.ofMinutes(properties.getSeatLockMinutes()));
        AppUser user = userRepository.getReferenceById(userId);
        seats.forEach(seat -> {
            seat.setStatus(SeatStatus.LOCKED);
            seat.setLockedBy(user);
            seat.setLockedUntil(lockedUntil);
        });
        try {
            // Il flush va fatto qui dentro: il conflitto di versione emerge solo quando si scrive sul DB
            performanceSeatRepository.saveAllAndFlush(seats);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new SeatUnavailableException("Some of the selected seats have just been taken by another user");
        }
        return seatMapper.toLockResponse(seats, lockedUntil, now);
    }

    @Override
    public void releaseSeats(Long performanceId, Long userId) {
        Instant now = Instant.now();
        List<PerformanceSeat> effectiveLocks = performanceSeatRepository
                .findHeldByUser(performanceId, userId, SeatStatus.LOCKED).stream()
                .filter(seat -> seat.getLockedUntil().isAfter(now))
                .toList();
        effectiveLocks.forEach(this::free);
        performanceSeatRepository.saveAll(effectiveLocks);
    }

    @Override
    public int releaseExpiredLocks() {
        return performanceSeatRepository.releaseExpiredLocks(SeatStatus.FREE, SeatStatus.LOCKED, Instant.now());
    }

    // Un posto si può bloccare se è libero, ha un blocco scaduto oppure è già bloccato dallo stesso utente
    private void assertAvailableFor(PerformanceSeat performanceSeat, Long userId, Instant now) {
        boolean locked = performanceSeat.getStatus() == SeatStatus.LOCKED;
        boolean free = performanceSeat.getStatus() == SeatStatus.FREE;
        boolean expired = locked && !performanceSeat.getLockedUntil().isAfter(now);
        boolean ownLock = locked && performanceSeat.getLockedBy() != null
                && performanceSeat.getLockedBy().getId().equals(userId);
        if (!(free || expired || ownLock)) {
            throw new SeatUnavailableException("Seat " + performanceSeat.getSeat().getRowLabel()
                    + performanceSeat.getSeat().getSeatNumber() + " is not available");
        }
    }

    private void free(PerformanceSeat performanceSeat) {
        performanceSeat.setStatus(SeatStatus.FREE);
        performanceSeat.setLockedUntil(null);
        performanceSeat.setLockedBy(null);
    }
}
