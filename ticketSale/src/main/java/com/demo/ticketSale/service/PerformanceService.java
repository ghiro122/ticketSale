package com.demo.ticketSale.service;


import com.demo.ticketSale.dto.request.PerformanceRequest;
import com.demo.ticketSale.dto.response.PerformanceResponse;
import com.demo.ticketSale.security.AuthenticatedUser;

import java.util.List;

public interface PerformanceService {

    List<PerformanceResponse> listPerformances(AuthenticatedUser admin);

    PerformanceResponse getPerformance(AuthenticatedUser admin, Long performanceId);

    // Crea la replica e una riga di disponibilità per ogni posto abilitato della sala
    PerformanceResponse createPerformance(AuthenticatedUser admin, PerformanceRequest request);

    // Modifica data, prezzo e spettacolo; la sala non si può cambiare
    PerformanceResponse updatePerformance(AuthenticatedUser admin, Long performanceId, PerformanceRequest request);

    // Elimina la replica solo se non ha mai avuto biglietti; altrimenti va annullata
    void deletePerformance(AuthenticatedUser admin, Long performanceId);
}
