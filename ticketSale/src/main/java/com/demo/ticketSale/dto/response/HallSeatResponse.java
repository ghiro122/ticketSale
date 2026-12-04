package com.demo.ticketSale.dto.response;

import lombok.Builder;
import lombok.Getter;

// Posto fisico di una sala, come lo vede l'admin (con il flag enabled)
@Getter
@Builder
public class HallSeatResponse {

    private final Long id;
    private final String row;
    private final int number;
    private final boolean accessible;
    private final boolean enabled;
}
