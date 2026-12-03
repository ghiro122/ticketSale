package com.demo.ticketSale.dto.response;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class DailySalesResponse {
    private final LocalDate date;
    private final Long ticketsSold;

    // Usato dalla query della dashboard, che raggruppa per anno, mese e giorno
    public DailySalesResponse(Integer year, Integer month, Integer day, Long ticketsSold) {
        this.date = LocalDate.of(year, month, day);
        this.ticketsSold = ticketsSold;
    }

    // Usato dal service per i giorni senza vendite
    public DailySalesResponse(LocalDate date, Long ticketsSold) {
        this.date = date;
        this.ticketsSold = ticketsSold;
    }
}
