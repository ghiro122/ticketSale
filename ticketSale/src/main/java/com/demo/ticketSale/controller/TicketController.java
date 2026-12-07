package com.demo.ticketSale.controller;

import com.demo.ticketSale.dto.response.TicketResponse;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/me/tickets")
    public List<TicketResponse> listTickets(@AuthenticationPrincipal AuthenticatedUser user) {
        return ticketService.listTickets(user.getId());
    }

    @PostMapping("/tickets/{id}/cancel")
    public TicketResponse cancelTicket(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return ticketService.cancelTicket(user.getId(), id);
    }
}
