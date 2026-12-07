package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.dto.response.DailySalesResponse;
import com.demo.ticketSale.dto.response.DashboardResponse;
import com.demo.ticketSale.repository.FeedbackRepo;
import com.demo.ticketSale.repository.PerformanceSeatRepo;
import com.demo.ticketSale.repository.TicketRepo;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.security.TheatreAccessGuard;
import com.demo.ticketSale.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private static final int SALES_DAYS = 30;

    private final TheatreAccessGuard theatreAccessGuard;
    private final PerformanceSeatRepo performanceSeatRepository;
    private final TicketRepo ticketRepository;
    private final FeedbackRepo feedbackRepository;

    @Override
    public DashboardResponse getDashboard(AuthenticatedUser admin) {
        Long theatreId = theatreAccessGuard.requireTheatreId(admin);
        return DashboardResponse.builder()
                .revenue(ticketRepository.sumPriceByTheatre(theatreId).orElse(BigDecimal.ZERO))
                .occupancy(performanceSeatRepository.findOccupancyByTheatre(theatreId))
                .dailySales(dailySales(theatreId))
                .showRatings(feedbackRepository.findRatingsByTheatre(theatreId))
                .build();
    }

    // Ultimi 30 giorni, oggi compreso, con zero nei giorni senza vendite
    private List<DailySalesResponse> dailySales(Long theatreId) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);
        LocalDate firstDay = today.minusDays(SALES_DAYS - 1L);
        Instant since = firstDay.atStartOfDay(zone).toInstant();

        Map<LocalDate, Long> soldByDay = ticketRepository.findDailySalesByTheatre(theatreId, since).stream()
                .collect(Collectors.toMap(DailySalesResponse::getDate, DailySalesResponse::getTicketsSold));
        return firstDay.datesUntil(today.plusDays(1))
                .map(day -> new DailySalesResponse(day, soldByDay.getOrDefault(day, 0L)))
                .toList();
    }
}
