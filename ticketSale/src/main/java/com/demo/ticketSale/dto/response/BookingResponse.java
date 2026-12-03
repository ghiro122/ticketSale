package com.demo.ticketSale.dto.response;

import com.demo.ticketSale.entity.enums.BookingStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Builder
public class BookingResponse {

    private final Long id;
    private final BookingStatus status;
    private final BigDecimal totalAmount;
    private final Instant createdAt;
    private final List<TicketResponse> tickets;
}
