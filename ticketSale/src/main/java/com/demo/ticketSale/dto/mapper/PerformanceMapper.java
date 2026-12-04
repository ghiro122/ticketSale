package com.demo.ticketSale.dto.mapper;

import com.demo.ticketSale.dto.response.PerformanceResponse;
import com.demo.ticketSale.entity.Performance;
import org.springframework.stereotype.Component;

@Component
public class PerformanceMapper {
    public PerformanceResponse toResponse(Performance performance) {
        return PerformanceResponse.builder()
                .id(performance.getId())
                .showId(performance.getShow().getId())
                .showTitle(performance.getShow().getTitle())
                .hallId(performance.getHall().getId())
                .hallName(performance.getHall().getName())
                .startsAt(performance.getStartsAt())
                .basePrice(performance.getBasePrice())
                .status(performance.getStatus())
                .build();
    }
}
