package com.demo.ticketSale.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
public class LockResponse {

    private final List<SeatResponse> seats;
    private final Instant lockedUntil;
}
