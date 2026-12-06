package com.demo.ticketSale.controller;

import com.demo.ticketSale.dto.request.SeatSelectionRequest;
import com.demo.ticketSale.dto.response.LockResponse;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.service.SeatLockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/performances/{performanceId}/locks")
@RequiredArgsConstructor
public class SeatLockController {

    private final SeatLockService seatLockService;

    @PostMapping
    public LockResponse lock(@AuthenticationPrincipal AuthenticatedUser user,
                             @PathVariable Long performanceId,
                             @Valid @RequestBody SeatSelectionRequest request) {
        return seatLockService.lockSeats(performanceId, request.getSeatIds(), user.getId());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long performanceId) {
        seatLockService.releaseSeats(performanceId, user.getId());
    }
}
