package com.demo.ticketSale.service;

import com.demo.ticketSale.dto.response.DashboardResponse;
import com.demo.ticketSale.security.AuthenticatedUser;

public interface DashboardService {
    // Statistiche del teatro dell'admin: occupazione, incassi, vendite e voti
    DashboardResponse getDashboard(AuthenticatedUser admin);
}
