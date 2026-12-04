package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.dto.mapper.HallMapper;
import com.demo.ticketSale.dto.mapper.SeatMapper;
import com.demo.ticketSale.dto.request.GenerateSeatsRequest;
import com.demo.ticketSale.dto.request.HallRequest;
import com.demo.ticketSale.dto.request.UpdateSeatsRequest;
import com.demo.ticketSale.dto.response.HallResponse;
import com.demo.ticketSale.dto.response.HallSeatResponse;
import com.demo.ticketSale.entity.Hall;
import com.demo.ticketSale.entity.Seat;
import com.demo.ticketSale.exception.BusinessRuleException;
import com.demo.ticketSale.exception.DuplicateResourceException;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.repository.HallRepo;
import com.demo.ticketSale.repository.PerformanceRepo;
import com.demo.ticketSale.repository.SeatRepo;
import com.demo.ticketSale.repository.TheatreRepo;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.security.TheatreAccessGuard;
import com.demo.ticketSale.service.HallService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HallServiceImpl implements HallService {

    private final HallRepo hallRepository;
    private final SeatRepo seatRepository;
    private final PerformanceRepo performanceRepository;
    private final TheatreRepo theatreRepository;
    private final TheatreAccessGuard accessGuard;
    private final HallMapper hallMapper;
    private final SeatMapper seatMapper;

    @Override
    public List<HallResponse> listHalls(AuthenticatedUser admin) {
        Long theatreId = accessGuard.requireTheatreId(admin);
        return hallRepository.findByTheatreIdOrderByName(theatreId).stream()
                .map(hallMapper::toResponse)
                .toList();
    }

    @Override
    public HallResponse getHall(AuthenticatedUser admin, Long hallId) {
        return hallMapper.toResponse(findHall(admin, hallId));
    }

    @Override
    @Transactional
    public HallResponse createHall(AuthenticatedUser admin, HallRequest request) {
        Long theatreId = accessGuard.requireTheatreId(admin);
        String name = request.getName().trim();
        if (hallRepository.existsByTheatreIdAndName(theatreId, name)) {
            throw new DuplicateResourceException("Hall name already in use");
        }
        Hall hall = new Hall();
        hall.setTheatre(theatreRepository.getReferenceById(theatreId));
        hall.setName(name);
        return hallMapper.toResponse(hallRepository.save(hall));
    }

    @Override
    @Transactional
    public HallResponse updateHall(AuthenticatedUser admin, Long hallId, HallRequest request) {
        Hall hall = findHall(admin, hallId);
        String name = request.getName().trim();
        if (hallRepository.existsByTheatreIdAndNameAndIdNot(hall.getTheatre().getId(), name, hallId)) {
            throw new DuplicateResourceException("Hall name already in use");
        }
        hall.setName(name);
        return hallMapper.toResponse(hall);
    }

    @Override
    @Transactional
    public void deleteHall(AuthenticatedUser admin, Long hallId) {
        Hall hall = findHall(admin, hallId);
        if (performanceRepository.existsByHallId(hallId)) {
            throw new BusinessRuleException("Hall has performances and cannot be deleted");
        }
        seatRepository.deleteByHallId(hallId);
        hallRepository.delete(hall);
    }

    @Override
    public List<HallSeatResponse> listSeats(AuthenticatedUser admin, Long hallId) {
        findHall(admin, hallId);
        return seatRepository.findByHallIdOrderByRowLabelAscSeatNumberAsc(hallId).stream()
                .map(seatMapper::toHallSeatResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<HallSeatResponse> generateSeats(AuthenticatedUser admin, Long hallId,
                                                GenerateSeatsRequest request) {
        Hall hall = findHall(admin, hallId);
        if (seatRepository.existsByHallId(hallId)) {
            throw new BusinessRuleException("Hall already has seats");
        }
        List<Seat> seats = new ArrayList<>();
        for (int row = 0; row < request.getRows(); row++) {
            String rowLabel = String.valueOf((char) ('A' + row));
            for (int number = 1; number <= request.getSeatsPerRow(); number++) {
                Seat seat = new Seat();
                seat.setHall(hall);
                seat.setRowLabel(rowLabel);
                seat.setSeatNumber(number);
                seats.add(seat);
            }
        }
        return seatRepository.saveAll(seats).stream()
                .map(seatMapper::toHallSeatResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<HallSeatResponse> updateSeats(AuthenticatedUser admin, Long hallId,
                                              UpdateSeatsRequest request) {
        accessGuard.requireTheatreId(admin);
        if (request.getAccessible() == null && request.getEnabled() == null) {
            throw new BusinessRuleException("At least one of accessible and enabled must be provided");
        }
        findHall(admin, hallId);
        // Tolgo i doppioni, così il confronto con i posti trovati è corretto
        Set<Long> seatIds = new LinkedHashSet<>(request.getSeatIds());
        List<Seat> seats = seatRepository.findByIdInAndHallId(seatIds, hallId);
        if (seats.size() != seatIds.size()) {
            throw new ResourceNotFoundException("Some seats were not found in this hall");
        }
        for (Seat seat : seats) {
            if (request.getAccessible() != null) {
                seat.setAccessible(request.getAccessible());
            }
            if (request.getEnabled() != null) {
                seat.setEnabled(request.getEnabled());
            }
        }
        return seats.stream()
                .sorted(Comparator.comparing(Seat::getRowLabel).thenComparingInt(Seat::getSeatNumber))
                .map(seatMapper::toHallSeatResponse)
                .toList();
    }

    // Cerca la sala solo tra quelle del teatro dell'admin: le altre risultano inesistenti (404)
    private Hall findHall(AuthenticatedUser admin, Long hallId) {
        Long theatreId = accessGuard.requireTheatreId(admin);
        return hallRepository.findByIdAndTheatreId(hallId, theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Hall not found"));
    }
}
