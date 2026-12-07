package com.demo.ticketSale.controller;

import com.demo.ticketSale.dto.request.PerformanceRequest;
import com.demo.ticketSale.dto.response.PerformanceResponse;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.service.PerformanceCancellationService;
import com.demo.ticketSale.service.PerformanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/performances")
@PreAuthorize("hasRole('THEATRE_ADMIN')")
@RequiredArgsConstructor
public class AdminPerformanceController {

    private final PerformanceService performanceService;
    private final PerformanceCancellationService performanceCancellationService;

    @GetMapping
    public List<PerformanceResponse> list(@AuthenticationPrincipal AuthenticatedUser admin) {
        return performanceService.listPerformances(admin);
    }

    @GetMapping("/{id}")
    public PerformanceResponse get(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id) {
        return performanceService.getPerformance(admin, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PerformanceResponse create(@AuthenticationPrincipal AuthenticatedUser admin,
                                      @Valid @RequestBody PerformanceRequest request) {
        return performanceService.createPerformance(admin, request);
    }

    @PutMapping("/{id}")
    public PerformanceResponse update(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id,
                                      @Valid @RequestBody PerformanceRequest request) {
        return performanceService.updatePerformance(admin, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id) {
        performanceService.deletePerformance(admin, id);
    }

    @PostMapping("/{id}/cancel")
    public PerformanceResponse cancel(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id) {
        return performanceCancellationService.cancel(admin, id);
    }
}
