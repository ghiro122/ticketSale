package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.dto.mapper.SeatMapper;
import com.demo.ticketSale.dto.mapper.ShowMapper;
import com.demo.ticketSale.dto.mapper.TheatreMapper;
import com.demo.ticketSale.dto.response.SeatResponse;
import com.demo.ticketSale.dto.response.ShowResponse;
import com.demo.ticketSale.dto.response.TheatreResponse;
import com.demo.ticketSale.entity.Performance;
import com.demo.ticketSale.entity.Theatre;
import com.demo.ticketSale.entity.TheatreShow;
import com.demo.ticketSale.entity.enums.PerformanceStatus;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.repository.PerformanceRepo;
import com.demo.ticketSale.repository.PerformanceSeatRepo;
import com.demo.ticketSale.repository.TheatreRepo;
import com.demo.ticketSale.repository.TheatreShowRepo;
import com.demo.ticketSale.service.CatalogueService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogueServiceImpl implements CatalogueService {

    // Limite superiore usato quando il client non indica "to"
    private static final Instant FAR_FUTURE = Instant.parse("9999-12-31T23:59:59Z");

    private final TheatreRepo theatreRepository;
    private final TheatreShowRepo showRepository;
    private final PerformanceRepo performanceRepository;
    private final PerformanceSeatRepo performanceSeatRepository;
    private final TheatreMapper theatreMapper;
    private final ShowMapper showMapper;
    private final SeatMapper seatMapper;

    @Override
    public List<TheatreResponse> listTheatres() {
        return theatreRepository.findByActiveTrueOrderByName().stream()
                .map(theatreMapper::toResponse)
                .toList();
    }

    @Override
    public TheatreResponse getTheatre(String slug) {
        return theatreMapper.toResponse(findActiveTheatre(slug));
    }

    @Override
    public List<ShowResponse> listShows(String slug, String genre, Instant from, Instant to) {
        Theatre theatre = findActiveTheatre(slug);
        Instant now = Instant.now();
        // Il catalogo mostra solo repliche future: un "from" nel passato viene portato a ora
        Instant start = (from == null || from.isBefore(now)) ? now : from;
        Instant end = to == null ? FAR_FUTURE : to;
        String genreFilter = (genre == null || genre.isBlank()) ? null : genre.trim();
        List<TheatreShow> shows = showRepository.findCatalogue(
                theatre.getId(), genreFilter, PerformanceStatus.SCHEDULED, start, end);
        return withPerformances(shows, start, end);
    }

    @Override
    public ShowResponse getShow(Long showId) {
        TheatreShow show = showRepository.findByIdAndActiveTrue(showId)
                .filter(found -> found.getTheatre().isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));
        return withPerformances(List.of(show), Instant.now(), FAR_FUTURE).getFirst();
    }

    @Override
    public List<SeatResponse> getSeatMap(Long performanceId) {
        Performance performance = performanceRepository.findById(performanceId)
                .filter(this::isVisible)
                .orElseThrow(() -> new ResourceNotFoundException("Performance not found"));
        Instant now = Instant.now();
        return performanceSeatRepository.findSeatMap(performance.getId()).stream()
                .map(performanceSeat -> seatMapper.toResponse(performanceSeat, now))
                .toList();
    }

    private Theatre findActiveTheatre(String slug) {
        return theatreRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));
    }

    // Una replica è visibile al pubblico se è in programma e lo sono anche il suo spettacolo e il suo teatro
    private boolean isVisible(Performance performance) {
        return performance.getStatus() == PerformanceStatus.SCHEDULED
                && performance.getShow().isActive()
                && performance.getShow().getTheatre().isActive();
    }

    // Carica le repliche di tutti gli spettacoli con una sola query e le assegna a ciascuno
    private List<ShowResponse> withPerformances(List<TheatreShow> shows, Instant from, Instant to) {
        if (shows.isEmpty()) {
            return List.of();
        }
        List<Long> showIds = shows.stream().map(TheatreShow::getId).toList();
        Map<Long, List<Performance>> performancesByShow = performanceRepository
                .findByShowIds(showIds, PerformanceStatus.SCHEDULED, from, to).stream()
                .collect(Collectors.groupingBy(performance -> performance.getShow().getId()));
        return shows.stream()
                .map(show -> showMapper.toResponse(show, performancesByShow.getOrDefault(show.getId(), List.of())))
                .toList();
    }
}
