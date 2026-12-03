package com.demo.ticketSale.dto.response;

import com.demo.ticketSale.entity.enums.TicketStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class TicketResponse {

    private final Long id;
    private final UUID code;
    private final Long bookingId;
    private final Long performanceId;
    private final String showTitle;
    private final String hallName;
    private final Instant startsAt;
    private final String row;
    private final int number;
    private final BigDecimal price;
    private final TicketStatus status;
}
