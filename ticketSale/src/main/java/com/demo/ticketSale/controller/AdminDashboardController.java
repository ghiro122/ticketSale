package com.demo.ticketSale.controller;

import com.demo.ticketSale.dto.response.DashboardResponse;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('THEATRE_ADMIN')")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public DashboardResponse getDashboard(@AuthenticationPrincipal AuthenticatedUser admin) {
        return dashboardService.getDashboard(admin);
    }
}
