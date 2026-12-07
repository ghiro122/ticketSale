package com.demo.ticketSale.service;

import com.demo.ticketSale.dto.response.PerformanceResponse;
import com.demo.ticketSale.security.AuthenticatedUser;

public interface PerformanceCancellationService {
    // Annulla una replica del teatro dell'admin: biglietti annullati, posti liberi, rimborsi simulati
    PerformanceResponse cancel(AuthenticatedUser admin, Long performanceId);
}
