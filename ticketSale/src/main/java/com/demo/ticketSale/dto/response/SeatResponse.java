package com.demo.ticketSale.dto.response;

import com.demo.ticketSale.entity.enums.SeatStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SeatResponse {

    // id del seat fisico
    private final Long seatId;
    private final String row;
    private final int number;
    private final boolean accessible;
    private final SeatStatus status;
}