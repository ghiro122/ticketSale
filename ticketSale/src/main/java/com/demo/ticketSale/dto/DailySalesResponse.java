package com.demo.ticketSale.dto;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class DailySalesResponse {
    private final LocalDate date;
    private final Long ticketsSold;

    public DailySalesResponse(Integer year, Integer month, Integer day, Long ticketsSold) {
        this.date = LocalDate.of(year, month, day);
        this.ticketsSold = ticketsSold;
    }
}
