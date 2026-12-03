package com.demo.ticketSale.dto.response;

import com.demo.ticketSale.entity.enums.PerformanceStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Builder
public class PerformanceResponse {

    private final Long id;
    private final Long showId;
    private final String showTitle;
    private final Long hallId;
    private final String hallName;
    private final Instant startsAt;
    private final BigDecimal basePrice;
    private final PerformanceStatus status;
}
