package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.dto.mapper.BookingMapper;
import com.demo.ticketSale.dto.response.BookingResponse;
import com.demo.ticketSale.entity.Booking;
import com.demo.ticketSale.entity.Performance;
import com.demo.ticketSale.entity.PerformanceSeat;
import com.demo.ticketSale.entity.Ticket;
import com.demo.ticketSale.entity.enums.BookingStatus;
import com.demo.ticketSale.entity.enums.SeatStatus;
import com.demo.ticketSale.entity.enums.TicketStatus;
import com.demo.ticketSale.exception.BusinessRuleException;
import com.demo.ticketSale.exception.LockExpiredException;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.repository.*;
import com.demo.ticketSale.service.BookingService;
import com.demo.ticketSale.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingServiceImpl implements BookingService {

    private static final int MAX_SEATS_PER_BOOKING = 6;

    private final PerformanceRepo performanceRepository;
    private final PerformanceSeatRepo performanceSeatRepository;
    private final BookingRepo bookingRepository;
    private final TicketRepo ticketRepository;
    private final AppUserRepo userRepository;
    private final PaymentService paymentService;
    private final BookingMapper bookingMapper;

    @Override
    public BookingResponse checkout(Long userId, Long performanceId, Collection<Long> seatIds,
                                    String idempotencyKey) {
        // Stessa chiave già usata: restituisco la prenotazione esistente senza fare altro
        Optional<Booking> existing = bookingRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        Instant now = Instant.now();
        Set<Long> requestedIds = new LinkedHashSet<>(seatIds);
        if (requestedIds.isEmpty() || requestedIds.size() > MAX_SEATS_PER_BOOKING) {
            throw new BusinessRuleException("You can book between 1 and " + MAX_SEATS_PER_BOOKING + " seats at a time");
        }
        Performance performance = performanceRepository.findById(performanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Performance not found"));
        if (!performance.isOpenForBooking(now)) {
            throw new BusinessRuleException("Performance is not open for booking");
        }
        List<PerformanceSeat> seats = performanceSeatRepository.findByPerformanceIdAndSeatIds(performanceId, requestedIds);
        if (seats.size() != requestedIds.size()) {
            throw new ResourceNotFoundException("Some seats do not belong to this performance");
        }
        seats.forEach(seat -> assertLockedBy(seat, userId, now));

        BigDecimal price = performance.getBasePrice();
        // La prenotazione nasce PENDING: l'insert occupa subito la chiave di idempotenza,
        // così due richieste identiche e simultanee non possono addebitare due volte
        Booking booking = new Booking();
        booking.setUser(userRepository.getReferenceById(userId));
        booking.setTotalAmount(price.multiply(BigDecimal.valueOf(seats.size())));
        booking.setStatus(BookingStatus.PENDING);
        booking.setIdempotencyKey(idempotencyKey);
        bookingRepository.save(booking);

        seats.forEach(this::markSold);
        flushSeats(seats);

        List<Ticket> tickets = seats.stream().map(seat -> newTicket(booking, seat, price)).toList();
        ticketRepository.saveAll(tickets);

        // Il pagamento è l'ultimo passo: se viene rifiutato l'eccezione annulla tutta la transazione,
        // quindi nulla risulta venduto e i blocchi restano com'erano fino alla scadenza
        if (!paymentService.charge(userId, booking.getTotalAmount())) {
            throw new BusinessRuleException("Payment declined");
        }
        booking.setStatus(BookingStatus.PAID);
        return bookingMapper.toResponse(booking, tickets);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> listBookings(Long userId) {
        List<Booking> bookings = bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (bookings.isEmpty()) {
            return List.of();
        }
        List<Long> bookingIds = bookings.stream().map(Booking::getId).toList();
        return bookingMapper.toResponses(bookings, ticketRepository.findDetailedByBookingIds(bookingIds));
    }

    private BookingResponse toResponse(Booking booking) {
        return bookingMapper.toResponse(booking, ticketRepository.findDetailedByBookingIds(List.of(booking.getId())));
    }

    // Il posto deve essere bloccato da questo utente con un blocco ancora valido
    private void assertLockedBy(PerformanceSeat performanceSeat, Long userId, Instant now) {
        boolean lockedByUser = performanceSeat.getStatus() == SeatStatus.LOCKED
                && performanceSeat.getLockedBy() != null
                && performanceSeat.getLockedBy().getId().equals(userId)
                && performanceSeat.getLockedUntil().isAfter(now);
        if (!lockedByUser) {
            throw new LockExpiredException("Seat " + performanceSeat.getSeat().getRowLabel()
                    + performanceSeat.getSeat().getSeatNumber() + " is not locked by you or its lock has expired");
        }
    }

    private void markSold(PerformanceSeat performanceSeat) {
        performanceSeat.setStatus(SeatStatus.SOLD);
        performanceSeat.setLockedUntil(null);
        performanceSeat.setLockedBy(null);
    }

    // Scrivo i posti prima del pagamento: un conflitto di versione emerge qui, prima di addebitare
    private void flushSeats(List<PerformanceSeat> seats) {
        try {
            performanceSeatRepository.saveAllAndFlush(seats);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new LockExpiredException("Some of the selected seats were modified by another request");
        }
    }

    private Ticket newTicket(Booking booking, PerformanceSeat performanceSeat, BigDecimal price) {
        Ticket ticket = new Ticket();
        ticket.setCode(UUID.randomUUID());
        ticket.setBooking(booking);
        ticket.setPerformanceSeat(performanceSeat);
        ticket.setPrice(price);
        ticket.setStatus(TicketStatus.VALID);
        return ticket;
    }
}
