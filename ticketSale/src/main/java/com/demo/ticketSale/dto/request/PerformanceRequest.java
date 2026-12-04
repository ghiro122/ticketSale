package com.demo.ticketSale.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class PerformanceRequest {

    @NotNull
    private Long showId;

    @NotNull
    private Long hallId;

    @NotNull
    @Future
    private Instant startsAt;

    // Come NUMERIC(8,2): fino a 6 cifre intere e 2 decimali
    @NotNull
    @PositiveOrZero
    @Digits(integer = 6, fraction = 2)
    private BigDecimal basePrice;
}
