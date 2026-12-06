package com.demo.ticketSale.controller;

import com.demo.ticketSale.dto.request.SeatSelectionRequest;
import com.demo.ticketSale.dto.response.BookingResponse;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.service.BookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/performances/{performanceId}/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse checkout(@AuthenticationPrincipal AuthenticatedUser user,
                                    @PathVariable Long performanceId,
                                    @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 64) String idempotencyKey,
                                    @Valid @RequestBody SeatSelectionRequest request) {
        return bookingService.checkout(user.getId(), performanceId, request.getSeatIds(), idempotencyKey);
    }

    @GetMapping("/me/bookings")
    public List<BookingResponse> listBookings(@AuthenticationPrincipal AuthenticatedUser user) {
        return bookingService.listBookings(user.getId());
    }
}
